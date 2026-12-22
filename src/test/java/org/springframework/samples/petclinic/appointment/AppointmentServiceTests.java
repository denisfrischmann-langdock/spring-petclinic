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

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.samples.petclinic.owner.Visit;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.samples.petclinic.vet.VetRepository;
import org.springframework.validation.BeanPropertyBindingResult;
import org.springframework.validation.Errors;
import org.springframework.validation.FieldError;

/**
 * Unit tests for {@link AppointmentService} using a fixed clock.
 */
@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class AppointmentServiceTests {

	/** Wednesday. */
	private static final LocalDate TODAY = LocalDate.of(2025, 6, 11);

	private static final LocalTime NOW = LocalTime.of(10, 10);

	private static final LocalDate TOMORROW = TODAY.plusDays(1);

	private static final LocalDate SATURDAY = LocalDate.of(2025, 6, 14);

	private static final LocalDate SUNDAY = LocalDate.of(2025, 6, 15);

	@Mock
	private AppointmentRepository appointments;

	@Mock
	private VetRepository vets;

	private AppointmentService service;

	private Vet vet;

	@BeforeEach
	void setUp() {
		Clock clock = Clock.fixed(Instant.parse("2025-06-11T10:10:00Z"), ZoneOffset.UTC);
		this.service = new AppointmentService(this.appointments, this.vets, clock);
		this.vet = vet(1, "James", "Carter");
		given(this.vets.findById(1)).willReturn(Optional.of(this.vet));
		given(this.appointments.existsByVetIdAndDateAndStartTime(any(), any(), any())).willReturn(false);
		given(this.appointments.findByVetIdAndDate(any(), any())).willReturn(List.of());
		given(this.appointments.findScheduleForDate(any())).willReturn(List.of());
	}

	private static Vet vet(int id, String firstName, String lastName) {
		Vet vet = new Vet();
		vet.setId(id);
		vet.setFirstName(firstName);
		vet.setLastName(lastName);
		return vet;
	}

	private Visit visit(LocalDate date, LocalTime start) {
		Visit visit = new Visit();
		visit.setVet(this.vet);
		visit.setDate(date);
		visit.setStartTime(start);
		visit.setDescription("checkup");
		return visit;
	}

	private static Visit booked(LocalDate date, LocalTime start) {
		Visit visit = new Visit();
		visit.setId(100 + start.getHour() * 2 + start.getMinute() / 30);
		visit.setDate(date);
		visit.setStartTime(start);
		return visit;
	}

	private static Errors validate(AppointmentService service, Visit visit) {
		Errors errors = new BeanPropertyBindingResult(visit, "visit");
		service.validateBooking(visit, errors);
		return errors;
	}

	private static void assertSingleError(Errors errors, String field, String code) {
		assertThat(errors.getErrorCount()).as(errors.toString()).isEqualTo(1);
		FieldError error = errors.getFieldError(field);
		assertThat(error).as(errors.toString()).isNotNull();
		assertThat(error.getCode()).isEqualTo(code);
	}

	// --- validateBooking

	@Test
	void validBookingHasNoErrors() {
		Errors errors = validate(this.service, visit(TOMORROW, LocalTime.of(9, 0)));
		assertThat(errors.hasErrors()).as(errors.toString()).isFalse();
	}

	@Test
	void openingSlotIsAccepted() {
		assertThat(validate(this.service, visit(TOMORROW, LocalTime.of(8, 0))).hasErrors()).isFalse();
	}

	@Test
	void lastSlotIsAccepted() {
		assertThat(validate(this.service, visit(TOMORROW, LocalTime.of(16, 30))).hasErrors()).isFalse();
	}

	@Test
	void closingTimeIsRejected() {
		assertSingleError(validate(this.service, visit(TOMORROW, LocalTime.of(17, 0))), "startTime",
				"appointment.outsideHours");
	}

	@Test
	void beforeOpeningIsRejected() {
		assertSingleError(validate(this.service, visit(TOMORROW, LocalTime.of(7, 30))), "startTime",
				"appointment.outsideHours");
	}

	@Test
	void misalignedStartIsRejected() {
		assertSingleError(validate(this.service, visit(TOMORROW, LocalTime.of(8, 15))), "startTime",
				"appointment.outsideHours");
	}

	@Test
	void missingVetIsRejected() {
		Visit visit = visit(TOMORROW, LocalTime.of(9, 0));
		visit.setVet(null);
		assertSingleError(validate(this.service, visit), "vet", "appointment.vetRequired");
	}

	@Test
	void missingSlotIsRejected() {
		assertSingleError(validate(this.service, visit(TOMORROW, null)), "startTime", "appointment.slotRequired");
	}

	@Test
	void saturdayIsRejected() {
		Errors errors = validate(this.service, visit(SATURDAY, LocalTime.of(9, 0)));
		assertThat(errors.getFieldError("date")).as(errors.toString()).isNotNull();
		assertThat(errors.getFieldError("date").getCode()).isEqualTo("appointment.weekend");
	}

	@Test
	void sundayIsRejected() {
		Errors errors = validate(this.service, visit(SUNDAY, LocalTime.of(9, 0)));
		assertThat(errors.getFieldError("date")).as(errors.toString()).isNotNull();
		assertThat(errors.getFieldError("date").getCode()).isEqualTo("appointment.weekend");
	}

	@Test
	void slotEarlierTodayIsRejected() {
		assertSingleError(validate(this.service, visit(TODAY, LocalTime.of(10, 0))), "date", "typeMismatch.visitDate");
	}

	@Test
	void laterSlotTodayIsRejectedBecauseBookingsStartTomorrow() {
		assertSingleError(validate(this.service, visit(TODAY, LocalTime.of(16, 0))), "date", "typeMismatch.visitDate");
	}

	@Test
	void pastDateIsRejected() {
		assertSingleError(validate(this.service, visit(TODAY.minusDays(1), LocalTime.of(16, 0))), "date",
				"typeMismatch.visitDate");
	}

	@Test
	void missingDateIsRejected() {
		assertSingleError(validate(this.service, visit(null, LocalTime.of(9, 0))), "date", "appointment.dateRequired");
	}

	@Test
	void existingDateErrorIsNotDuplicated() {
		Visit visit = visit(TODAY, LocalTime.of(16, 0));
		Errors errors = new BeanPropertyBindingResult(visit, "visit");
		errors.rejectValue("date", "typeMismatch.visitDate");
		this.service.validateBooking(visit, errors);
		assertThat(errors.getErrorCount()).isEqualTo(1);
	}

	@Test
	void bindingErrorOnSlotIsNotFollowedBySlotRequired() {
		Visit visit = visit(TOMORROW, null);
		Errors errors = new BeanPropertyBindingResult(visit, "visit");
		errors.rejectValue("startTime", "typeMismatch.startTime");
		this.service.validateBooking(visit, errors);
		assertThat(errors.getFieldErrors("startTime")).hasSize(1);
		assertThat(errors.getFieldError("startTime").getCode()).isEqualTo("typeMismatch.startTime");
	}

	@Test
	void nextBookableWorkingDaySkipsWeekend() {
		// clock is Wednesday 2025-06-11
		assertThat(this.service.earliestBookableDate()).isEqualTo(TOMORROW);
		assertThat(this.service.nextBookableWorkingDay()).isEqualTo(TOMORROW);
		AppointmentService friday = new AppointmentService(this.appointments, this.vets,
				Clock.fixed(Instant.parse("2025-06-13T10:00:00Z"), ZoneOffset.UTC));
		assertThat(friday.nextBookableWorkingDay()).isEqualTo(LocalDate.of(2025, 6, 16));
	}

	@Test
	void doubleBookingIsRejected() {
		given(this.appointments.existsByVetIdAndDateAndStartTime(1, TOMORROW, LocalTime.of(9, 0))).willReturn(true);
		assertSingleError(validate(this.service, visit(TOMORROW, LocalTime.of(9, 0))), "startTime",
				"appointment.doubleBooked");
	}

	@Test
	void otherVetSameSlotIsNotDoubleBooked() {
		given(this.appointments.existsByVetIdAndDateAndStartTime(2, TOMORROW, LocalTime.of(9, 0))).willReturn(true);
		assertThat(validate(this.service, visit(TOMORROW, LocalTime.of(9, 0))).hasErrors()).isFalse();
	}

	@Test
	void missingVetAndSlotReportBothErrors() {
		Visit visit = visit(TOMORROW, null);
		visit.setVet(null);
		Errors errors = validate(this.service, visit);
		assertThat(errors.getFieldError("vet").getCode()).isEqualTo("appointment.vetRequired");
		assertThat(errors.getFieldError("startTime").getCode()).isEqualTo("appointment.slotRequired");
	}

	// --- findFreeSlots

	@Test
	void freeSlotsForFreeFutureDayAreAllSlots() {
		assertThat(this.service.findFreeSlots(1, TOMORROW)).isEqualTo(TimeSlots.all());
	}

	@Test
	void freeSlotsExcludeBookedSlots() {
		given(this.appointments.findByVetIdAndDate(1, TOMORROW))
			.willReturn(List.of(booked(TOMORROW, LocalTime.of(8, 0)), booked(TOMORROW, LocalTime.of(13, 30))));
		given(this.appointments.existsByVetIdAndDateAndStartTime(1, TOMORROW, LocalTime.of(8, 0))).willReturn(true);
		given(this.appointments.existsByVetIdAndDateAndStartTime(1, TOMORROW, LocalTime.of(13, 30))).willReturn(true);
		List<LocalTime> free = this.service.findFreeSlots(1, TOMORROW);
		assertThat(free).hasSize(16).doesNotContain(LocalTime.of(8, 0), LocalTime.of(13, 30));
		assertThat(free).contains(LocalTime.of(8, 30), LocalTime.of(16, 30));
	}

	@Test
	void freeSlotsEmptyForToday() {
		assertThat(this.service.findFreeSlots(1, TODAY)).isEmpty();
	}

	@Test
	void freeSlotsEmptyForUnknownVet() {
		given(this.vets.findById(999)).willReturn(Optional.empty());
		assertThat(this.service.findFreeSlots(999, TOMORROW)).isEmpty();
	}

	@Test
	void freeSlotsEmptyOnWeekend() {
		assertThat(this.service.findFreeSlots(1, SATURDAY)).isEmpty();
		assertThat(this.service.findFreeSlots(1, SUNDAY)).isEmpty();
	}

	@Test
	void freeSlotsEmptyForPastDate() {
		assertThat(this.service.findFreeSlots(1, TODAY.minusDays(1))).isEmpty();
	}

	@Test
	void freeSlotsEmptyForNullArguments() {
		assertThat(this.service.findFreeSlots(null, TOMORROW)).isEmpty();
		assertThat(this.service.findFreeSlots(1, null)).isEmpty();
	}

	// --- schedule

	@Test
	void scheduleHasEighteenSlotsPerVetSortedByName() {
		Vet zed = vet(2, "Ann", "Zed");
		Vet adams = vet(3, "Bob", "Adams");
		given(this.vets.findAll()).willReturn(List.of(zed, this.vet, adams));
		ScheduledAppointment appointment = new ScheduledAppointment(7, TOMORROW, LocalTime.of(9, 0), "checkup", 1, 10,
				"George", "Franklin", 20, "Leo");
		given(this.appointments.findScheduleForDate(TOMORROW)).willReturn(List.of(appointment));

		List<VetSchedule> schedule = this.service.getSchedule(TOMORROW);

		assertThat(schedule).hasSize(3);
		assertThat(schedule).extracting(s -> s.vet().getLastName()).containsExactly("Adams", "Carter", "Zed");
		assertThat(schedule).allSatisfy(s -> assertThat(s.slots()).hasSize(18));
		assertThat(schedule).allSatisfy(
				s -> assertThat(s.slots()).extracting(ScheduleSlot::start).containsExactlyElementsOf(TimeSlots.all()));

		VetSchedule carter = schedule.get(1);
		assertThat(carter.appointmentCount()).isEqualTo(1);
		ScheduleSlot nine = carter.slots().get(2);
		assertThat(nine.start()).isEqualTo(LocalTime.of(9, 0));
		assertThat(nine.end()).isEqualTo(LocalTime.of(9, 30));
		assertThat(nine.isFree()).isFalse();
		assertThat(nine.appointment()).isEqualTo(appointment);
		assertThat(carter.slots().stream().filter(ScheduleSlot::isFree).count()).isEqualTo(17);

		assertThat(schedule.get(0).appointmentCount()).isZero();
		assertThat(schedule.get(0).slots()).allMatch(ScheduleSlot::isFree);
	}

	@Test
	void scheduledAppointmentDerivedValues() {
		ScheduledAppointment appointment = new ScheduledAppointment(7, TOMORROW, LocalTime.of(16, 30), "checkup", 1, 10,
				"George", "Franklin", 20, "Leo");
		assertThat(appointment.endTime()).isEqualTo(LocalTime.of(17, 0));
		assertThat(appointment.ownerName()).contains("George").contains("Franklin");
	}

	@Test
	void visitEndTimeIsThirtyMinutesAfterStart() {
		assertThat(visit(TOMORROW, LocalTime.of(9, 30)).getEndTime()).isEqualTo(LocalTime.of(10, 0));
		assertThat(visit(TOMORROW, null).getEndTime()).isNull();
	}

}
