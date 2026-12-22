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

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.willAnswer;
import static org.mockito.BDDMockito.willThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.samples.petclinic.appointment.AppointmentService;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.springframework.validation.Errors;

/**
 * Test class for {@link VisitController}
 *
 * @author Colin But
 * @author Wick Dynex
 */
@WebMvcTest(VisitController.class)
@Import(VisitControllerTests.ClockConfiguration.class)
@DisabledInNativeImage
@DisabledInAotMode
class VisitControllerTests {

	private static final int TEST_OWNER_ID = 1;

	private static final int TEST_PET_ID = 1;

	@Autowired
	private MockMvc mockMvc;

	private static final int TEST_VET_ID = 3;

	@TestConfiguration
	static class ClockConfiguration {

		@Bean
		Clock clock() {
			return Clock.systemDefaultZone();
		}

	}

	@MockitoBean
	private OwnerRepository owners;

	@MockitoBean
	private AppointmentService appointments;

	private Vet vet;

	@BeforeEach
	void init() {
		given(this.appointments.nextBookableWorkingDay()).willReturn(LocalDate.now().plusDays(1));
		Owner owner = new Owner();
		Pet pet = new Pet();
		owner.addPet(pet);
		pet.setId(TEST_PET_ID);
		given(this.owners.findById(TEST_OWNER_ID)).willReturn(Optional.of(owner));

		this.vet = new Vet();
		this.vet.setId(TEST_VET_ID);
		this.vet.setFirstName("Linda");
		this.vet.setLastName("Douglas");
		given(this.appointments.findAllVets()).willReturn(List.of(this.vet));
		given(this.appointments.findVet(TEST_VET_ID)).willReturn(Optional.of(this.vet));
	}

	@Test
	void initNewVisitForm() throws Exception {
		mockMvc.perform(get("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdateVisitForm"));
	}

	@Test
	void processNewVisitFormSuccess() throws Exception {
		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
				.param("name", "George")
				.param("date", LocalDate.now().plusDays(1).toString())
				.param("description", "Visit Description"))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/owners/{ownerId}"));
	}

	@Test
	void processNewVisitFormHasErrors() throws Exception {
		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID).param("name",
					"George"))
			.andExpect(model().attributeHasErrors("visit"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdateVisitForm"));
	}

	@Test
	void processNewVisitFormHasErrorsWhenVisitDateIsNotInFuture() throws Exception {
		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
				.param("name", "George")
				.param("date", LocalDate.now().toString())
				.param("description", "Visit Description"))
			.andExpect(model().attributeHasFieldErrors("visit", "date"))
			.andExpect(model().attributeHasFieldErrorCode("visit", "date", "typeMismatch.visitDate"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdateVisitForm"));
	}

	@Test
	void processNewVisitFormHasErrorsWhenDescriptionIsTooLong() throws Exception {
		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
				.param("name", "George")
				.param("date", LocalDate.now().plusDays(1).toString())
				.param("description", "a".repeat(256)))
			.andExpect(model().attributeHasFieldErrors("visit", "description"))
			.andExpect(status().isOk())
			.andExpect(view().name("pets/createOrUpdateVisitForm"));
	}

	@Test
	void initNewVisitFormHasVetsAndEmptyFreeSlots() throws Exception {
		mockMvc.perform(get("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID))
			.andExpect(status().isOk())
			.andExpect(model().attribute("vets", List.of(this.vet)))
			.andExpect(model().attribute("freeSlots", empty()))
			.andExpect(content().string(containsString("Douglas")));
	}

	@Test
	void processNewVisitFormWithAppointmentSuccess() throws Exception {
		LocalDate date = LocalDate.now().plusDays(1);
		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
				.param("date", date.toString())
				.param("vet", String.valueOf(TEST_VET_ID))
				.param("startTime", "09:30")
				.param("description", "Visit Description"))
			.andExpect(status().is3xxRedirection())
			.andExpect(view().name("redirect:/owners/{ownerId}"));
		verify(this.appointments).validateBooking(
				argThat(v -> v.getVet() == this.vet && LocalTime.of(9, 30).equals(v.getStartTime())),
				any(Errors.class));
		verify(this.owners).save(any(Owner.class));
	}

	@Test
	void processNewVisitFormWithErrorsKeepsVetsAndFreeSlots() throws Exception {
		LocalDate date = LocalDate.now().plusDays(1);
		given(this.appointments.findFreeSlots(TEST_VET_ID, date))
			.willReturn(List.of(LocalTime.of(8, 0), LocalTime.of(8, 30)));
		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
				.param("date", date.toString())
				.param("vet", String.valueOf(TEST_VET_ID))
				.param("startTime", "09:30")
				.param("description", ""))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrors("visit", "description"))
			.andExpect(model().attribute("vets", List.of(this.vet)))
			.andExpect(model().attribute("freeSlots", hasSize(2)))
			.andExpect(content().string(containsString("08:30")))
			.andExpect(view().name("pets/createOrUpdateVisitForm"));
		verify(this.owners, never()).save(any(Owner.class));
	}

	@Test
	void processNewVisitFormShowsBookingValidationErrors() throws Exception {
		willAnswer(invocation -> {
			Errors errors = invocation.getArgument(1);
			errors.rejectValue("vet", "appointment.vetRequired");
			errors.rejectValue("startTime", "appointment.outsideHours");
			return null;
		}).given(this.appointments).validateBooking(any(Visit.class), any(Errors.class));
		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
				.param("date", LocalDate.now().plusDays(1).toString())
				.param("startTime", "07:30")
				.param("description", "Visit Description"))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrorCode("visit", "vet", "appointment.vetRequired"))
			.andExpect(model().attributeHasFieldErrorCode("visit", "startTime", "appointment.outsideHours"))
			.andExpect(content().string(containsString("Please choose a veterinarian")))
			.andExpect(content().string(containsString("between 08:00 and 16:30")))
			.andExpect(view().name("pets/createOrUpdateVisitForm"));
		verify(this.owners, never()).save(any(Owner.class));
	}

	@Test
	void processNewVisitFormShowsDoubleBookingFromValidation() throws Exception {
		willAnswer(invocation -> {
			Errors errors = invocation.getArgument(1);
			errors.rejectValue("startTime", "appointment.doubleBooked");
			return null;
		}).given(this.appointments).validateBooking(any(Visit.class), any(Errors.class));
		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
				.param("date", LocalDate.now().plusDays(1).toString())
				.param("vet", String.valueOf(TEST_VET_ID))
				.param("startTime", "09:00")
				.param("description", "Visit Description"))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrorCode("visit", "startTime", "appointment.doubleBooked"))
			.andExpect(content().string(containsString("already booked")))
			.andExpect(view().name("pets/createOrUpdateVisitForm"));
	}

	@Test
	void processNewVisitFormHandlesConcurrentDoubleBooking() throws Exception {
		willThrow(new DataIntegrityViolationException(
				"Unique index or primary key violation: \"PUBLIC.UNIQUE_VET_APPOINTMENT_INDEX_A\""))
			.given(this.owners)
			.save(any(Owner.class));
		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
				.param("date", LocalDate.now().plusDays(1).toString())
				.param("vet", String.valueOf(TEST_VET_ID))
				.param("startTime", "09:00")
				.param("description", "Visit Description"))
			.andExpect(status().isOk())
			.andExpect(model().attributeHasFieldErrorCode("visit", "startTime", "appointment.doubleBooked"))
			.andExpect(model().attributeExists("vets", "freeSlots"))
			.andExpect(view().name("pets/createOrUpdateVisitForm"));
	}

	@Test
	void unknownVetIdIsBoundAsNull() throws Exception {
		mockMvc
			.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
				.param("date", LocalDate.now().plusDays(1).toString())
				.param("vet", "999")
				.param("startTime", "09:00")
				.param("description", "Visit Description"))
			.andExpect(status().is3xxRedirection());
		verify(this.appointments).validateBooking(argThat(v -> v.getVet() == null), any(Errors.class));
	}

	@Test
	void unrelatedIntegrityViolationIsNotReportedAsDoubleBooking() {
		Vet vet = new Vet();
		vet.setId(1);
		given(this.appointments.findVet(1)).willReturn(Optional.of(vet));
		willThrow(new DataIntegrityViolationException("FK violation: FK_VISITS_VETS")).given(this.owners)
			.save(any(Owner.class));
		assertThatThrownBy(
				() -> mockMvc.perform(post("/owners/{ownerId}/pets/{petId}/visits/new", TEST_OWNER_ID, TEST_PET_ID)
					.param("date", LocalDate.now().plusDays(1).toString())
					.param("vet", "1")
					.param("startTime", "09:00")
					.param("description", "Visit Description")))
			.hasRootCauseInstanceOf(DataIntegrityViolationException.class);
	}

}
