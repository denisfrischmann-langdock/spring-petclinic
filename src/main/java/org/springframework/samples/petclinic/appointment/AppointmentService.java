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
import java.time.LocalDateTime;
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
	 * {@code null}, the day is a weekend or lies in the past
	 */
	public List<LocalTime> findFreeSlots(Integer vetId, LocalDate date) {
		if (vetId == null || date == null || !TimeSlots.isWorkingDay(date)) {
			return List.of();
		}
		LocalDateTime now = LocalDateTime.now(this.clock);
		if (date.isBefore(now.toLocalDate())) {
			return List.of();
		}
		Set<LocalTime> booked = this.appointments.findByVetIdAndDate(vetId, date)
			.stream()
			.map(Visit::getStartTime)
			.filter(Objects::nonNull)
			.collect(Collectors.toSet());
		return TimeSlots.all()
			.stream()
			.filter((slot) -> !booked.contains(slot))
			.filter((slot) -> date.atTime(slot).isAfter(now))
			.toList();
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
		if (vet == null) {
			errors.rejectValue("vet", "appointment.vetRequired");
		}
		if (startTime == null) {
			errors.rejectValue("startTime", "appointment.slotRequired");
		}
		if (date != null && !TimeSlots.isWorkingDay(date)) {
			errors.rejectValue("date", "appointment.weekend");
		}
		if (startTime == null) {
			return;
		}
		if (!TimeSlots.isValidSlotStart(startTime)) {
			errors.rejectValue("startTime", "appointment.outsideHours");
			return;
		}
		if (date == null) {
			return;
		}
		if (date.atTime(startTime).isBefore(LocalDateTime.now(this.clock))) {
			errors.rejectValue("startTime", "appointment.inPast");
			return;
		}
		if (vet != null && vet.getId() != null && visit.isNew()
				&& this.appointments.existsByVetIdAndDateAndStartTime(vet.getId(), date, startTime)) {
			errors.rejectValue("startTime", "appointment.doubleBooked");
		}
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
