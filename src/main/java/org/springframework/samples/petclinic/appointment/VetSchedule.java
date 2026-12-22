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

import java.util.List;

import org.springframework.samples.petclinic.vet.Vet;

/**
 * The schedule of one vet for one day.
 *
 * @param vet the vet
 * @param slots all slots of the day in chronological order
 * @author Spring PetClinic Team
 */
public record VetSchedule(Vet vet, List<ScheduleSlot> slots) {

	/**
	 * Returns the number of booked slots.
	 * @return the number of appointments of the vet on that day
	 */
	public int appointmentCount() {
		return (int) this.slots.stream().filter((slot) -> !slot.isFree()).count();
	}

}
