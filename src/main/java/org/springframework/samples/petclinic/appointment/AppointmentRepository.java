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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import org.springframework.samples.petclinic.owner.Visit;
import org.springframework.transaction.annotation.Transactional;

/**
 * Repository for querying {@link Visit}s that are booked as vet appointments.
 *
 * @author Spring PetClinic Team
 */
public interface AppointmentRepository extends Repository<Visit, Integer> {

	/**
	 * Whether the given vet already has an appointment in the given slot.
	 * @param vetId the id of the vet
	 * @param date the day of the appointment
	 * @param startTime the start of the slot
	 * @return {@code true} if the slot is already booked
	 */
	@Transactional(readOnly = true)
	boolean existsByVetIdAndDateAndStartTime(Integer vetId, LocalDate date, LocalTime startTime);

	/**
	 * Retrieve all visits of a vet on the given day.
	 * @param vetId the id of the vet
	 * @param date the day
	 * @return the visits of the vet on that day
	 */
	@Transactional(readOnly = true)
	List<Visit> findByVetIdAndDate(Integer vetId, LocalDate date);

	/**
	 * Retrieve all appointments (visits with a vet and a start time) of the given day,
	 * together with pet and owner details, ordered by start time.
	 * @param date the day
	 * @return the appointments of that day
	 */
	@Transactional(readOnly = true)
	@Query("""
			SELECT new org.springframework.samples.petclinic.appointment.ScheduledAppointment(
				v.id, v.date, v.startTime, v.description, vet.id,
				o.id, o.firstName, o.lastName, p.id, p.name)
			FROM Owner o JOIN o.pets p JOIN p.visits v JOIN v.vet vet
			WHERE v.date = :date AND v.startTime IS NOT NULL
			ORDER BY v.startTime, vet.lastName, vet.firstName
			""")
	List<ScheduledAppointment> findScheduleForDate(@Param("date") LocalDate date);

}
