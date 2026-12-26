package com.acme.requestmanagement.request;

import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.validation.autoconfigure.ValidationAutoConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import jakarta.validation.ConstraintViolationException;

@SpringJUnitConfig({
        RequestService.class,
        ValidationAutoConfiguration.class
})
public class RequestServiceIT {

    @Autowired
    RequestService requestService;

    @MockitoBean
    RequestRepository requestRepository;

    @Test
    void createRequest_requestWithEmptyTitleFails() {
        Request requestWithNullTitle = new Request(null, RequestStatus.TODO, "description");

        assertThrows(ConstraintViolationException.class, () -> {
            requestService.createRequest(requestWithNullTitle);
        });

        Request requestWithEmptyTitle = new Request("", RequestStatus.TODO, "description");
        assertThrows(ConstraintViolationException.class, () -> {
            requestService.createRequest(requestWithEmptyTitle);
        });

    }

    @Test
    void updateRequest_emptyingTitleThrowsException() {
        assertThrows(ConstraintViolationException.class, () -> {
            requestService.updateRequest(1234L, "", RequestStatus.TODO,
                    "another description");
        });
    }

}
