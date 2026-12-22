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

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link TimeSlots}.
 */
class TimeSlotsTests {

	@Test
	void allReturnsEighteenHalfHourSlotsFromOpeningToLastStart() {
		List<LocalTime> slots = TimeSlots.all();
		assertThat(slots).hasSize(18);
		assertThat(slots.get(0)).isEqualTo(LocalTime.of(8, 0));
		assertThat(slots.get(1)).isEqualTo(LocalTime.of(8, 30));
		assertThat(slots.get(17)).isEqualTo(LocalTime.of(16, 30));
		assertThat(slots).isSorted().doesNotHaveDuplicates();
	}

	@Test
	void constantsDescribeOpeningHours() {
		assertThat(TimeSlots.OPENING).isEqualTo(LocalTime.of(8, 0));
		assertThat(TimeSlots.CLOSING).isEqualTo(LocalTime.of(17, 0));
		assertThat(TimeSlots.SLOT_LENGTH.toMinutes()).isEqualTo(30);
	}

	@Test
	void workingDaysAreMondayToFriday() {
		// 2025-06-09 is a Monday
		LocalDate monday = LocalDate.of(2025, 6, 9);
		for (int i = 0; i < 5; i++) {
			assertThat(TimeSlots.isWorkingDay(monday.plusDays(i))).isTrue();
		}
		assertThat(TimeSlots.isWorkingDay(monday.plusDays(5))).isFalse();
		assertThat(TimeSlots.isWorkingDay(monday.plusDays(6))).isFalse();
	}

	@Test
	void validSlotStartsAreAlignedAndWithinOpeningHours() {
		assertThat(TimeSlots.isValidSlotStart(LocalTime.of(8, 0))).isTrue();
		assertThat(TimeSlots.isValidSlotStart(LocalTime.of(12, 30))).isTrue();
		assertThat(TimeSlots.isValidSlotStart(LocalTime.of(16, 30))).isTrue();
	}

	@Test
	void invalidSlotStartsAreRejected() {
		assertThat(TimeSlots.isValidSlotStart(LocalTime.of(7, 30))).isFalse();
		assertThat(TimeSlots.isValidSlotStart(LocalTime.of(8, 15))).isFalse();
		assertThat(TimeSlots.isValidSlotStart(LocalTime.of(17, 0))).isFalse();
		assertThat(TimeSlots.isValidSlotStart(LocalTime.of(23, 30))).isFalse();
		assertThat(TimeSlots.isValidSlotStart(LocalTime.of(10, 0, 30))).isFalse();
	}

	@Test
	void everySlotFromAllIsValid() {
		assertThat(TimeSlots.all()).allMatch(TimeSlots::isValidSlotStart);
	}

}
