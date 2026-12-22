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
package org.springframework.samples.petclinic.appointment;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.samples.petclinic.owner.Visit;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.samples.petclinic.vet.VetRepository;
import org.springframework.stereotype.Service;
import org.springframework.validation.Errors;

/**
 * Business logic for booking vet appointments: free slot calculation, booking validation
 * and the daily schedule.
 *
 * @author Spring PetClinic Team
 */
@Service
public class AppointmentService {

	private final AppointmentRepository appointments;

	private final VetRepository vets;

	private final Clock clock;

	public AppointmentService(AppointmentRepository appointments, VetRepository vets, Clock clock) {
		this.appointments = appointments;
		this.vets = vets;
		this.clock = clock;
	}

	/**
	 * Returns the slots of the given vet that can still be booked on the given day.
	 * @param vetId the id of the vet
	 * @param date the day
	 * @return the free slot start times in chronological order; empty if an argument is
	 * {@code null}, the vet is unknown, the day is a weekend or before
	 * {@link #earliestBookableDate()}
	 */
	public List<LocalTime> findFreeSlots(Integer vetId, LocalDate date) {
		if (vetId == null || date == null || !TimeSlots.isWorkingDay(date)) {
			return List.of();
		}
		if (date.isBefore(earliestBookableDate()) || this.vets.findById(vetId).isEmpty()) {
			return List.of();
		}
		Set<LocalTime> booked = this.appointments.findByVetIdAndDate(vetId, date)
			.stream()
			.map(Visit::getStartTime)
			.filter(Objects::nonNull)
			.collect(Collectors.toSet());
		return TimeSlots.all().stream().filter((slot) -> !booked.contains(slot)).toList();
	}

	/**
	 * Validates that the given visit can be booked as an appointment and registers errors
	 * for every violated rule.
	 * @param visit the visit to validate
	 * @param errors the errors to register violations with
	 */
	public void validateBooking(Visit visit, Errors errors) {
		Vet vet = visit.getVet();
		LocalDate date = visit.getDate();
		LocalTime startTime = visit.getStartTime();
		// skip "required" errors when binding already rejected the submitted value
		if (vet == null && !errors.hasFieldErrors("vet")) {
			errors.rejectValue("vet", "appointment.vetRequired");
		}
		if (startTime == null && !errors.hasFieldErrors("startTime")) {
			errors.rejectValue("startTime", "appointment.slotRequired");
		}
		if (date == null) {
			if (!errors.hasFieldErrors("date")) {
				errors.rejectValue("date", "appointment.dateRequired");
			}
		}
		else if (!TimeSlots.isWorkingDay(date)) {
			errors.rejectValue("date", "appointment.weekend");
		}
		else if (date.isBefore(earliestBookableDate()) && !errors.hasFieldErrors("date")) {
			errors.rejectValue("date", "typeMismatch.visitDate");
		}
		if (startTime == null) {
			return;
		}
		if (!TimeSlots.isValidSlotStart(startTime)) {
			errors.rejectValue("startTime", "appointment.outsideHours");
			return;
		}
		if (date == null || errors.hasFieldErrors("date")) {
			return;
		}
		if (vet != null && vet.getId() != null && visit.isNew()
				&& this.appointments.existsByVetIdAndDateAndStartTime(vet.getId(), date, startTime)) {
			errors.rejectValue("startTime", "appointment.doubleBooked");
		}
	}

	/**
	 * Appointments can be booked from tomorrow on (same-day bookings are handled by
	 * phone, matching the existing "visit date must be in the future" rule).
	 * @return the first day that can be booked
	 */
	public LocalDate earliestBookableDate() {
		return LocalDate.now(this.clock).plusDays(1);
	}

	/**
	 * Returns the first working day on which appointments can be booked; used as the
	 * default date of the visit form.
	 * @return the first bookable weekday
	 */
	public LocalDate nextBookableWorkingDay() {
		LocalDate day = earliestBookableDate();
		while (!TimeSlots.isWorkingDay(day)) {
			day = day.plusDays(1);
		}
		return day;
	}

	/**
	 * Returns the schedule of every vet for the given day.
	 * @param date the day
	 * @return one schedule per vet, sorted by last and first name, each containing all
	 * slots of the day
	 */
	public List<VetSchedule> getSchedule(LocalDate date) {
		Map<Integer, Map<LocalTime, ScheduledAppointment>> byVet = new HashMap<>();
		for (ScheduledAppointment appointment : this.appointments.findScheduleForDate(date)) {
			byVet.computeIfAbsent(appointment.vetId(), (id) -> new HashMap<>())
				.putIfAbsent(appointment.startTime(), appointment);
		}
		List<VetSchedule> schedules = new ArrayList<>();
		for (Vet vet : sortedVets()) {
			Map<LocalTime, ScheduledAppointment> booked = byVet.getOrDefault(vet.getId(), Map.of());
			List<ScheduleSlot> slots = TimeSlots.all()
				.stream()
				.map((start) -> new ScheduleSlot(start, start.plus(TimeSlots.SLOT_LENGTH), booked.get(start)))
				.toList();
			schedules.add(new VetSchedule(vet, slots));
		}
		return schedules;
	}

	/**
	 * Retrieve a vet by id.
	 * @param id the id of the vet
	 * @return the vet, or empty if {@code id} is {@code null} or unknown
	 */
	public Optional<Vet> findVet(Integer id) {
		return (id != null) ? this.vets.findById(id) : Optional.empty();
	}

	/**
	 * Retrieve all vets, sorted by last and first name.
	 * @return all vets
	 */
	public Collection<Vet> findAllVets() {
		return sortedVets();
	}

	private List<Vet> sortedVets() {
		return this.vets.findAll()
			.stream()
			.sorted(Comparator.comparing(Vet::getLastName, Comparator.nullsLast(Comparator.naturalOrder()))
				.thenComparing(Vet::getFirstName, Comparator.nullsLast(Comparator.naturalOrder())))
			.toList();
	}

}
