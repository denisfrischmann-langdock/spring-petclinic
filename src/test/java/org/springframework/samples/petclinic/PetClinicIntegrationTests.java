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

package org.springframework.samples.petclinic;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.DayOfWeek;
import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.SpringBootTest.WebEnvironment;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.samples.petclinic.vet.VetRepository;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;

@SpringBootTest(webEnvironment = WebEnvironment.RANDOM_PORT, properties = "logging.level.sql=DEBUG")
public class PetClinicIntegrationTests {

	@LocalServerPort
	int port;

	@Autowired
	private VetRepository vets;

	@Test
	void findAll() {
		vets.findAll();
		vets.findAll(); // served from cache
	}

	@Test
	void ownerDetails() {
		RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
		ResponseEntity<String> result = restClient.get().uri("/owners/1").retrieve().toEntity(String.class);
		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
	}

	@Test
	void ownerList() {
		RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
		ResponseEntity<String> result = restClient.get().uri("/owners?lastName=").retrieve().toEntity(String.class);
		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
	}

	@Test
	void petFormLocalization() {
		RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
		ResponseEntity<String> result = restClient.get()
			.uri("/owners/1/pets/new?lang=es")
			.retrieve()
			.toEntity(String.class);
		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(result.getBody()).contains("Nombre", "Fecha de nacimiento", "Tipo", "Agregar nueva mascota");
	}

	@Test
	void visitFormLocalization() {
		RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
		ResponseEntity<String> result = restClient.get()
			.uri("/owners/1/pets/1/visits/new?lang=es")
			.retrieve()
			.toEntity(String.class);
		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(result.getBody()).contains("Fecha", "Descripción");
	}

	@Test
	void scheduleShowsSeededAppointments() {
		RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
		LocalDate monday = LocalDate.now().with(DayOfWeek.MONDAY);
		ResponseEntity<String> result = restClient.get()
			.uri("/schedule?date=" + monday)
			.retrieve()
			.toEntity(String.class);
		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(result.getBody()).contains("schedule-booked");
	}

	@Test
	void ownerWithLegacyVisitsRenders() {
		RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
		ResponseEntity<String> result = restClient.get().uri("/owners/6").retrieve().toEntity(String.class);
		assertThat(result.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(result.getBody()).contains("rabies shot");
	}

	@Test
	void doubleBookingIsRejectedEndToEnd() {
		RestClient restClient = RestClient.builder().baseUrl("http://localhost:" + port).build();
		LocalDate day = LocalDate.now().plusWeeks(3).with(DayOfWeek.WEDNESDAY);
		MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
		form.add("date", day.toString());
		form.add("vet", "2");
		form.add("startTime", "14:00");
		form.add("description", "first booking");
		restClient.post()
			.uri("/owners/3/pets/3/visits/new")
			.contentType(MediaType.APPLICATION_FORM_URLENCODED)
			.body(form)
			.retrieve()
			.toBodilessEntity();

		form.set("description", "second booking");
		ResponseEntity<String> second = restClient.post()
			.uri("/owners/4/pets/5/visits/new")
			.contentType(MediaType.APPLICATION_FORM_URLENCODED)
			.body(form)
			.retrieve()
			.toEntity(String.class);
		assertThat(second.getStatusCode()).isEqualTo(HttpStatus.OK);
		assertThat(second.getBody()).contains("already booked");
	}

	public static void main(String[] args) {
		SpringApplication.run(PetClinicApplication.class, "--spring.docker.compose.lifecycle-management=NONE");
	}

}
