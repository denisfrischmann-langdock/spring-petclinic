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

import java.time.DayOfWeek;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.samples.petclinic.owner.Visit;

/**
 * Opening hours of the clinic and the fixed grid of bookable appointment slots.
 *
 * @author Spring PetClinic Team
 */
public final class TimeSlots {

	/**
	 * Time the first appointment of a day can start.
	 */
	public static final LocalTime OPENING = LocalTime.of(8, 0);

	/**
	 * Time the last appointment of a day has to end.
	 */
	public static final LocalTime CLOSING = LocalTime.of(17, 0);

	/**
	 * Length of every appointment slot.
	 */
	public static final Duration SLOT_LENGTH = Visit.APPOINTMENT_LENGTH;

	private static final List<LocalTime> ALL_SLOTS = createSlots();

	private TimeSlots() {
	}

	private static List<LocalTime> createSlots() {
		List<LocalTime> slots = new ArrayList<>();
		for (LocalTime start = OPENING; !start.plus(SLOT_LENGTH).isAfter(CLOSING); start = start.plus(SLOT_LENGTH)) {
			slots.add(start);
		}
		return Collections.unmodifiableList(slots);
	}

	/**
	 * Returns the start times of all slots of a working day, in chronological order.
	 * @return an unmodifiable list of slot start times (08:00 to 16:30)
	 */
	public static List<LocalTime> all() {
		return ALL_SLOTS;
	}

	/**
	 * Whether the clinic is open on the given date (Monday to Friday).
	 * @param date the date to check
	 * @return {@code true} for weekdays, {@code false} for weekends or {@code null}
	 */
	public static boolean isWorkingDay(LocalDate date) {
		if (date == null) {
			return false;
		}
		DayOfWeek day = date.getDayOfWeek();
		return day != DayOfWeek.SATURDAY && day != DayOfWeek.SUNDAY;
	}

	/**
	 * Whether the given time is the start of a bookable slot, i.e. on the hour or half
	 * hour and the whole slot lies within the opening hours.
	 * @param start the start time to check
	 * @return {@code true} if an appointment may start at that time
	 */
	public static boolean isValidSlotStart(LocalTime start) {
		if (start == null || start.getSecond() != 0 || start.getNano() != 0) {
			return false;
		}
		if (start.getMinute() % SLOT_LENGTH.toMinutes() != 0) {
			return false;
		}
		return !start.isBefore(OPENING) && !start.plus(SLOT_LENGTH).isAfter(CLOSING)
				&& start.isBefore(start.plus(SLOT_LENGTH));
	}

}
