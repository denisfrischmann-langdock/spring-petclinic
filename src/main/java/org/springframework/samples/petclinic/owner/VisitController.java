/*
 * Copyright 2012-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      https://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package org.springframework.samples.petclinic.owner;

import java.beans.PropertyEditorSupport;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.samples.petclinic.appointment.AppointmentService;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.InitBinder;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import jakarta.validation.Valid;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * @author Juergen Hoeller
 * @author Ken Krebs
 * @author Arjen Poutsma
 * @author Michael Isvy
 * @author Dave Syer
 * @author Wick Dynex
 */
@Controller
class VisitController {

	/** Name of the unique constraint guarding against double booked vets. */
	private static final String DOUBLE_BOOKING_CONSTRAINT = "unique_vet_appointment";

	private static final String VIEW_VISIT_FORM = "pets/createOrUpdateVisitForm";

	private final OwnerRepository owners;

	private final AppointmentService appointments;

	private final Clock clock;

	public VisitController(OwnerRepository owners, AppointmentService appointments, Clock clock) {
		this.owners = owners;
		this.appointments = appointments;
		this.clock = clock;
	}

	@InitBinder
	public void setAllowedFields(WebDataBinder dataBinder) {
		dataBinder.setAllowedFields("date", "description", "vet", "startTime");
		dataBinder.registerCustomEditor(Vet.class, new VetEditor(this.appointments));
	}

	/**
	 * Called before each and every @RequestMapping annotated method. 2 goals: - Make sure
	 * we always have fresh data - Since we do not use the session scope, make sure that
	 * Pet object always has an id (Even though id is not part of the form fields)
	 * @param petId
	 * @return Pet
	 */
	@ModelAttribute("visit")
	public Visit loadPetWithVisit(@PathVariable("ownerId") int ownerId, @PathVariable("petId") int petId,
			Map<String, Object> model) {
		Optional<Owner> optionalOwner = owners.findById(ownerId);
		Owner owner = optionalOwner.orElseThrow(() -> new IllegalArgumentException(
				"Owner not found with id: " + ownerId + ". Please ensure the ID is correct "));

		Pet pet = owner.getPet(petId);
		if (pet == null) {
			throw new IllegalArgumentException(
					"Pet with id " + petId + " not found for owner with id " + ownerId + ".");
		}
		model.put("pet", pet);
		model.put("owner", owner);

		Visit visit = new Visit();
		visit.setDate(this.appointments.nextBookableWorkingDay());
		pet.addVisit(visit);
		return visit;
	}

	@ModelAttribute("minVisitDate")
	public LocalDate minVisitDate() {
		return LocalDate.now(this.clock).plusDays(1);
	}

	@ModelAttribute("vets")
	public Collection<Vet> populateVets() {
		return this.appointments.findAllVets();
	}

	// Spring MVC calls method loadPetWithVisit(...) before initNewVisitForm is
	// called
	@GetMapping("/owners/{ownerId}/pets/{petId}/visits/new")
	public String initNewVisitForm(@ModelAttribute("visit") Visit visit, Model model) {
		addFreeSlots(visit, model);
		return VIEW_VISIT_FORM;
	}

	// Spring MVC calls method loadPetWithVisit(...) before processNewVisitForm is
	// called
	@PostMapping("/owners/{ownerId}/pets/{petId}/visits/new")
	public String processNewVisitForm(@ModelAttribute Owner owner, @PathVariable int petId, @Valid Visit visit,
			BindingResult result, Model model, RedirectAttributes redirectAttributes) {
		if (visit.getDate() != null && !visit.getDate().isAfter(LocalDate.now(this.clock))) {
			result.rejectValue("date", "typeMismatch.visitDate");
		}
		this.appointments.validateBooking(visit, result);

		if (result.hasErrors()) {
			addFreeSlots(visit, model);
			return VIEW_VISIT_FORM;
		}

		owner.addVisit(petId, visit);
		try {
			this.owners.save(owner);
		}
		catch (DataIntegrityViolationException ex) {
			if (!isDoubleBooking(ex)) {
				throw ex;
			}
			// another booking for the same vet and slot won the race
			result.rejectValue("startTime", "appointment.doubleBooked");
			addFreeSlots(visit, model);
			return VIEW_VISIT_FORM;
		}
		redirectAttributes.addFlashAttribute("message", "Your visit has been booked");
		return "redirect:/owners/{ownerId}";
	}

	private static boolean isDoubleBooking(DataIntegrityViolationException ex) {
		String message = String.valueOf(ex.getMostSpecificCause().getMessage()).toLowerCase(Locale.ROOT);
		return message.contains(DOUBLE_BOOKING_CONSTRAINT);
	}

	private void addFreeSlots(Visit visit, Model model) {
		List<LocalTime> freeSlots = List.of();
		if (visit.getVet() != null && visit.getDate() != null) {
			freeSlots = this.appointments.findFreeSlots(visit.getVet().getId(), visit.getDate());
		}
		model.addAttribute("freeSlots", freeSlots);
	}

	/**
	 * Converts the vet id submitted by the form into a {@link Vet} and back. Unknown or
	 * malformed ids are bound as {@code null}, which is then reported as a missing vet by
	 * the booking validation.
	 */
	private static final class VetEditor extends PropertyEditorSupport {

		private final AppointmentService appointments;

		VetEditor(AppointmentService appointments) {
			this.appointments = appointments;
		}

		@Override
		public void setAsText(String text) {
			if (!StringUtils.hasText(text)) {
				setValue(null);
				return;
			}
			Integer id;
			try {
				id = Integer.valueOf(text.trim());
			}
			catch (NumberFormatException ex) {
				setValue(null);
				return;
			}
			setValue(this.appointments.findVet(id).orElse(null));
		}

		@Override
		public String getAsText() {
			Object value = getValue();
			if (value instanceof Vet vet && vet.getId() != null) {
				return vet.getId().toString();
			}
			return "";
		}

	}

}
