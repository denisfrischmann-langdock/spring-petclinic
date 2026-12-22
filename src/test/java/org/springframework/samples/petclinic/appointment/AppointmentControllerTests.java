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

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasSize;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.DisabledInNativeImage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.samples.petclinic.vet.Vet;
import org.springframework.test.context.aot.DisabledInAotMode;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Test class for {@link AppointmentController}.
 */
@WebMvcTest(AppointmentController.class)
@Import(AppointmentControllerTests.FixedClockConfiguration.class)
@DisabledInNativeImage
@DisabledInAotMode
class AppointmentControllerTests {

	/** Wednesday. */
	private static final LocalDate TODAY = LocalDate.of(2025, 6, 11);

	@TestConfiguration
	static class FixedClockConfiguration {

		@Bean
		Clock clock() {
			return Clock.fixed(Instant.parse("2025-06-11T10:10:00Z"), ZoneOffset.UTC);
		}

	}

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private AppointmentService appointments;

	private List<VetSchedule> schedules;

	@BeforeEach
	void setUp() {
		Vet carter = new Vet();
		carter.setId(1);
		carter.setFirstName("James");
		carter.setLastName("Carter");
		Vet leary = new Vet();
		leary.setId(2);
		leary.setFirstName("Helen");
		leary.setLastName("Leary");
		ScheduledAppointment appointment = new ScheduledAppointment(7, TODAY, LocalTime.of(9, 0), "rabies shot", 1, 10,
				"George", "Franklin", 20, "Leo");
		this.schedules = List.of(schedule(carter, appointment), schedule(leary, null));
	}

	private static VetSchedule schedule(Vet vet, ScheduledAppointment appointment) {
		List<ScheduleSlot> slots = new ArrayList<>();
		for (LocalTime start : TimeSlots.all()) {
			ScheduledAppointment booked = appointment != null && appointment.startTime().equals(start) ? appointment
					: null;
			slots.add(new ScheduleSlot(start, start.plusMinutes(30), booked));
		}
		return new VetSchedule(vet, slots);
	}

	@Test
	void scheduleDefaultsToToday() throws Exception {
		given(this.appointments.getSchedule(TODAY)).willReturn(this.schedules);
		this.mockMvc.perform(get("/schedule"))
			.andExpect(status().isOk())
			.andExpect(view().name("schedule/daySchedule"))
			.andExpect(model().attribute("date", TODAY))
			.andExpect(model().attribute("today", TODAY))
			.andExpect(model().attribute("previousDay", TODAY.minusDays(1)))
			.andExpect(model().attribute("nextDay", TODAY.plusDays(1)))
			.andExpect(model().attribute("workingDay", true))
			.andExpect(model().attribute("schedules", this.schedules));
		verify(this.appointments).getSchedule(TODAY);
	}

	@Test
	void scheduleRendersBookedAppointment() throws Exception {
		given(this.appointments.getSchedule(TODAY)).willReturn(this.schedules);
		this.mockMvc.perform(get("/schedule"))
			.andExpect(status().isOk())
			.andExpect(content().string(containsString("Leo")))
			.andExpect(content().string(containsString("Carter")))
			.andExpect(content().string(containsString("/owners/10")));
	}

	@Test
	void scheduleForExplicitDate() throws Exception {
		LocalDate date = LocalDate.of(2025, 6, 13);
		given(this.appointments.getSchedule(date)).willReturn(this.schedules);
		this.mockMvc.perform(get("/schedule").param("date", "2025-06-13"))
			.andExpect(status().isOk())
			.andExpect(view().name("schedule/daySchedule"))
			.andExpect(model().attribute("date", date))
			.andExpect(model().attribute("today", TODAY))
			.andExpect(model().attribute("previousDay", LocalDate.of(2025, 6, 12)))
			.andExpect(model().attribute("nextDay", LocalDate.of(2025, 6, 14)))
			.andExpect(model().attribute("workingDay", true));
		verify(this.appointments).getSchedule(date);
	}

	@Test
	void scheduleForWeekendIsNotAWorkingDay() throws Exception {
		LocalDate saturday = LocalDate.of(2025, 6, 14);
		given(this.appointments.getSchedule(saturday)).willReturn(this.schedules);
		this.mockMvc.perform(get("/schedule").param("date", "2025-06-14"))
			.andExpect(status().isOk())
			.andExpect(view().name("schedule/daySchedule"))
			.andExpect(model().attribute("date", saturday))
			.andExpect(model().attribute("workingDay", false));
	}

	@Test
	void freeSlotsAsJson() throws Exception {
		LocalDate date = LocalDate.of(2025, 6, 12);
		given(this.appointments.findFreeSlots(1, date))
			.willReturn(List.of(LocalTime.of(8, 0), LocalTime.of(8, 30), LocalTime.of(14, 0)));
		this.mockMvc
			.perform(get("/appointments/free-slots").param("vetId", "1")
				.param("date", "2025-06-12")
				.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$", hasSize(3)))
			.andExpect(jsonPath("$[0]").value("08:00"))
			.andExpect(jsonPath("$[1]").value("08:30"))
			.andExpect(jsonPath("$[2]").value("14:00"));
	}

	@Test
	void freeSlotsEmptyArrayWhenNothingFree() throws Exception {
		LocalDate saturday = LocalDate.of(2025, 6, 14);
		given(this.appointments.findFreeSlots(1, saturday)).willReturn(List.of());
		this.mockMvc
			.perform(get("/appointments/free-slots").param("vetId", "1")
				.param("date", "2025-06-14")
				.accept(MediaType.APPLICATION_JSON))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$", hasSize(0)));
	}

}
