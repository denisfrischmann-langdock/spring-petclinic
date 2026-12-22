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

/**
 * Read model of a booked appointment as shown in the daily schedule.
 *
 * @param visitId the id of the visit
 * @param date the day of the appointment
 * @param startTime the start of the booked slot
 * @param description the reason for the visit
 * @param vetId the id of the vet the appointment is booked with
 * @param ownerId the id of the pet's owner
 * @param ownerFirstName the first name of the pet's owner
 * @param ownerLastName the last name of the pet's owner
 * @param petId the id of the pet
 * @param petName the name of the pet
 * @author Spring PetClinic Team
 */
public record ScheduledAppointment(Integer visitId, LocalDate date, LocalTime startTime, String description,
		Integer vetId, Integer ownerId, String ownerFirstName, String ownerLastName, Integer petId, String petName) {

	/**
	 * Returns the end of the booked slot.
	 * @return the start time plus the slot length, or {@code null} if no start time
	 */
	public LocalTime endTime() {
		return (this.startTime != null) ? this.startTime.plus(TimeSlots.SLOT_LENGTH) : null;
	}

	/**
	 * Returns the full name of the pet's owner.
	 * @return first and last name separated by a space
	 */
	public String ownerName() {
		return this.ownerFirstName + " " + this.ownerLastName;
	}

}
