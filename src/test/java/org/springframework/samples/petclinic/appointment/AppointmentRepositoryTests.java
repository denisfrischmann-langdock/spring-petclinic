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
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase.Replace;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.samples.petclinic.owner.Owner;
import org.springframework.samples.petclinic.owner.OwnerRepository;
import org.springframework.samples.petclinic.owner.Pet;
import org.springframework.samples.petclinic.owner.Visit;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.samples.petclinic.vet.VetRepository;

/**
 * Integration tests for {@link AppointmentRepository} against the seeded database.
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = Replace.NONE)
class AppointmentRepositoryTests {

	@Autowired
	private AppointmentRepository appointments;

	@Autowired
	private OwnerRepository owners;

	@Autowired
	private VetRepository vets;

	private static LocalDate monday() {
		return LocalDate.now().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
	}

	@Test
	void seedDataContainsAppointmentsForEveryWeekdayOfCurrentWeek() {
		int total = 0;
		Set<Integer> vetIds = new HashSet<>();
		for (int i = 0; i < 5; i++) {
			LocalDate day = monday().plusDays(i);
			List<ScheduledAppointment> schedule = this.appointments.findScheduleForDate(day);
			assertThat(schedule).as("appointments on %s", day).isNotEmpty();
			for (ScheduledAppointment appointment : schedule) {
				assertThat(appointment.date()).isEqualTo(day);
				assertThat(TimeSlots.isValidSlotStart(appointment.startTime())).isTrue();
				vetIds.add(appointment.vetId());
			}
			total += schedule.size();
		}
		assertThat(total).isGreaterThanOrEqualTo(20);
		assertThat(vetIds).hasSize(6);
	}

	@Test
	void scheduleQueryReturnsOwnerAndPetDetailsOrderedByStartTime() {
		List<ScheduledAppointment> schedule = this.appointments.findScheduleForDate(monday());
		assertThat(schedule).extracting(ScheduledAppointment::startTime).isSorted();
		ScheduledAppointment first = schedule.get(0);
		assertThat(first.visitId()).isNotNull();
		assertThat(first.ownerId()).isNotNull();
		assertThat(first.petId()).isNotNull();
		assertThat(first.petName()).isNotBlank();
		assertThat(first.ownerFirstName()).isNotBlank();
		assertThat(first.ownerLastName()).isNotBlank();
		assertThat(first.description()).isNotBlank();
		assertThat(first.endTime()).isEqualTo(first.startTime().plusMinutes(30));
	}

	@Test
	void scheduleQueryIgnoresLegacyVisitsWithoutVet() {
		assertThat(this.appointments.findScheduleForDate(LocalDate.of(2013, 1, 1))).isEmpty();
	}

	@Test
	void existsQueryMatchesSeededAppointment() {
		ScheduledAppointment seeded = this.appointments.findScheduleForDate(monday()).get(0);
		assertThat(
				this.appointments.existsByVetIdAndDateAndStartTime(seeded.vetId(), seeded.date(), seeded.startTime()))
			.isTrue();
		assertThat(this.appointments.existsByVetIdAndDateAndStartTime(seeded.vetId(), seeded.date().plusYears(10),
				seeded.startTime()))
			.isFalse();
	}

	@Test
	void findByVetIdAndDateReturnsVisitsOfThatVet() {
		ScheduledAppointment seeded = this.appointments.findScheduleForDate(monday()).get(0);
		List<Visit> visits = this.appointments.findByVetIdAndDate(seeded.vetId(), seeded.date());
		assertThat(visits).isNotEmpty();
		assertThat(visits).allSatisfy(v -> {
			assertThat(v.getVet().getId()).isEqualTo(seeded.vetId());
			assertThat(v.getDate()).isEqualTo(seeded.date());
		});
		assertThat(visits).extracting(Visit::getStartTime).contains(seeded.startTime());
	}

	@Test
	void newAppointmentIsPersistedWithVetAndStartTime() {
		LocalDate date = LocalDate.of(2099, 3, 2);
		Vet vet = this.vets.findById(1).orElseThrow();
		Owner owner = this.owners.findById(6).orElseThrow();
		Pet pet = owner.getPets().get(0);
		Visit visit = new Visit();
		visit.setDate(date);
		visit.setStartTime(LocalTime.of(9, 0));
		visit.setVet(vet);
		visit.setDescription("checkup");
		owner.addVisit(pet.getId(), visit);
		this.owners.saveAndFlush(owner);

		assertThat(this.appointments.existsByVetIdAndDateAndStartTime(1, date, LocalTime.of(9, 0))).isTrue();
		List<ScheduledAppointment> schedule = this.appointments.findScheduleForDate(date);
		assertThat(schedule).hasSize(1);
		assertThat(schedule.get(0).petId()).isEqualTo(pet.getId());
		assertThat(schedule.get(0).ownerId()).isEqualTo(6);
	}

	@Test
	void uniqueConstraintPreventsDoubleBooking() {
		ScheduledAppointment seeded = this.appointments.findScheduleForDate(monday()).get(0);
		Vet vet = this.vets.findById(seeded.vetId()).orElseThrow();
		Owner owner = this.owners.findById(1).orElseThrow();
		Pet pet = owner.getPets().get(0);
		Visit visit = new Visit();
		visit.setDate(seeded.date());
		visit.setStartTime(seeded.startTime());
		visit.setVet(vet);
		visit.setDescription("double booking");
		owner.addVisit(pet.getId(), visit);

		assertThrows(DataIntegrityViolationException.class, () -> this.owners.saveAndFlush(owner));
	}

}
