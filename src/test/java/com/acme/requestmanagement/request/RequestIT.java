package com.acme.requestmanagement.request;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureRestTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;
import org.testcontainers.postgresql.PostgreSQLContainer;

import com.acme.requestmanagement.request.dto.CreateRequestDto;
import com.acme.requestmanagement.request.dto.UpdateRequestDto;

import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class RequestIT {

    @Autowired
    private RequestRepository requestRepository;

    @Autowired
    private RestTestClient restClient;

    @Autowired
    private ObjectMapper objectMapper;

    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:18");

    @BeforeAll
    static void beforeAll() {
        postgres.start();
    }

    @AfterAll
    static void afterAll() {
        postgres.stop();
    }

    @BeforeEach
    void setup() {
        requestRepository.deleteAll();
    }

    @DynamicPropertySource
    static void setContextProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void shouldGetAllRequests() {
        List<Request> requestsSampleData = new ArrayList<Request>(
                Arrays.asList(
                        new Request("title 1", RequestStatus.TODO, "description 1"),
                        new Request("title 2", RequestStatus.TODO, "description 2")));
        System.out.println("Record set length to be saved:" + requestsSampleData.size());
        requestRepository.saveAll(requestsSampleData);

        restClient.get().uri("/requests").exchange().expectBody().jsonPath("$.length()").isEqualTo(2);

    }

    @Test
    void shouldCreateRequest() {
        CreateRequestDto request = new CreateRequestDto("title1234", "descrption");
        ResponseSpec response = restClient.post().uri("/requests").contentType(MediaType.APPLICATION_JSON)
                .body(objectMapper.writeValueAsString(request)).exchange();

        response.expectStatus().is2xxSuccessful();
        response.expectBody().jsonPath("$.['title']").isEqualTo(request.title());
        response.expectBody().jsonPath("$.['status']").isEqualTo(RequestStatus.TODO.toString());
        response.expectBody().jsonPath("$.['description']").isEqualTo(request.description());

        List<Request> requestListStored = requestRepository.findByTitle(request.title());
        assertEquals(1, requestListStored.size());

        assertEquals(request.title(), requestListStored.getFirst().getTitle());

    }

    @Test
    void shouldUpdateRequestInNominalUseCase() {
        Request existingEntity = requestRepository
                .save(new Request("initial title", RequestStatus.TODO, "initial description"));

        UpdateRequestDto updateRequestDTO = new UpdateRequestDto("another title", RequestStatus.DONE,
                "another description");

        restClient.put().uri("/requests/" + existingEntity.getId()).contentType(MediaType.APPLICATION_JSON)
                .body(objectMapper.writeValueAsString(updateRequestDTO)).exchange();

        Request updatedEntity = requestRepository.findById(existingEntity.getId()).get();
        assertEquals("another title", updatedEntity.getTitle());
        assertEquals("another description", updatedEntity.getDescription());
        assertEquals(RequestStatus.DONE, updatedEntity.getStatus());

    }

}
