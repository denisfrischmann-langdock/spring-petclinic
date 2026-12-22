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
import java.time.format.DateTimeFormatter;
import java.util.List;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

/**
 * Web endpoints for the vet appointment schedule: the daily schedule page and a small
 * JSON endpoint listing the free time slots of a vet, used by the visit form.
 */
@Controller
class AppointmentController {

	private static final DateTimeFormatter SLOT_FORMAT = DateTimeFormatter.ofPattern("HH:mm");

	private final AppointmentService appointments;

	private final Clock clock;

	AppointmentController(AppointmentService appointments, ObjectProvider<Clock> clock) {
		this.appointments = appointments;
		this.clock = clock.getIfAvailable(Clock::systemDefaultZone);
	}

	@GetMapping("/schedule")
	public String showDaySchedule(@RequestParam(name = "date",
			required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date, Model model) {
		LocalDate today = LocalDate.now(this.clock);
		LocalDate day = (date != null) ? date : today;
		List<VetSchedule> schedules = this.appointments.getSchedule(day);
		model.addAttribute("date", day);
		model.addAttribute("today", today);
		model.addAttribute("previousDay", day.minusDays(1));
		model.addAttribute("nextDay", day.plusDays(1));
		model.addAttribute("workingDay", TimeSlots.isWorkingDay(day));
		model.addAttribute("schedules", (schedules != null) ? schedules : List.of());
		model.addAttribute("timeSlots", TimeSlots.all());
		return "schedule/daySchedule";
	}

	@GetMapping("/appointments/free-slots")
	@ResponseBody
	public List<String> freeSlots(@RequestParam(name = "vetId", required = false) Integer vetId,
			@RequestParam(name = "date",
					required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
		List<LocalTime> slots = this.appointments.findFreeSlots(vetId, date);
		if (slots == null) {
			return List.of();
		}
		return slots.stream().map(SLOT_FORMAT::format).toList();
	}

}
