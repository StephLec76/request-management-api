package com.acme.requestmanagement.request;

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
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.client.RestTestClient;
import org.testcontainers.postgresql.PostgreSQLContainer;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureRestTestClient
class RequestIT {

    @Autowired
    private RequestRepository requestRepository;

    @Autowired
    private RestTestClient restClient;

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
        this.requestRepository.deleteAll();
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
        this.requestRepository.saveAll(requestsSampleData);

        this.restClient.get().uri("/requests").exchange().expectBody().jsonPath("$.length()").isEqualTo(2);

    }

}
