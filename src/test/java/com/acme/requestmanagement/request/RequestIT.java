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
import org.springframework.test.web.reactive.server.WebTestClient.RequestHeadersSpec;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.springframework.test.web.servlet.client.RestTestClient.ResponseSpec;
import org.springframework.web.bind.annotation.RequestHeader;
import org.testcontainers.postgresql.PostgreSQLContainer;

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
                        new Request("title 1", "status 1", "description 1"),
                        new Request("title 2", "status 2", "description 2")));
        System.out.println("Record set length to be saved:" + requestsSampleData.size());
        requestRepository.saveAll(requestsSampleData);

        restClient.get().uri("/requests").exchange().expectBody().jsonPath("$.length()").isEqualTo(2);

    }

    @Test
    void shouldCreateRequest() {
        Request request = new Request("title1234", "status", "descrption");
        ResponseSpec response = restClient.post().uri("/requests").contentType(MediaType.APPLICATION_JSON)
                .body(objectMapper.writeValueAsString(request)).exchange();

        response.expectStatus().is2xxSuccessful();
        response.expectBody().jsonPath("$.['title']").isEqualTo(request.getTitle());

        List<Request> requestListStored = requestRepository.findByTitle(request.getTitle());
        assertEquals(1, requestListStored.size());

        assertEquals(request.getTitle(), requestListStored.getFirst().getTitle());

    }

}
