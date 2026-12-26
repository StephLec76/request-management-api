package com.acme.requestmanagement.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.acme.requestmanagement.request.exception.InvalidStatusTransitionException;

import jakarta.persistence.EntityNotFoundException;

@ExtendWith(MockitoExtension.class)
public class RequestServiceTest {

    @Mock
    private RequestRepository requestRepository;

    @InjectMocks
    private RequestService requestService;

    @Test
    void getAll_returnsAllRequests() {

        List<Request> list = new ArrayList<Request>();
        list.add(new Request("title 1", RequestStatus.TODO, "description 1"));
        list.add(new Request("title 2", RequestStatus.IN_PROGRESS, "description 2"));
        list.add(new Request("title 3", RequestStatus.TODO, "description 3"));
        when(requestRepository.findAll()).thenReturn(list);

        List<Request> returnedList = requestService.getAll();

        assertEquals(3, returnedList.size());
        Request secondRequest = list.get(1);
        assertEquals("title 2", secondRequest.getTitle());
        assertEquals(RequestStatus.IN_PROGRESS, secondRequest.getStatus());
        assertEquals("description 2", secondRequest.getDescription());

    }

    @Test
    void updateRequest_unknownIdThrowsException() {

        Long notExistingId = Long.parseLong("1234");

        when(requestRepository.findById(notExistingId)).thenReturn(Optional.ofNullable(null));

        assertThrows(EntityNotFoundException.class, () -> {
            requestService.updateRequest(notExistingId, "a title", RequestStatus.IN_PROGRESS, "a description");
        });

    }

    @Test
    void updateRequest_settingBackToDoDoneRequestThrowsException() {
        Long existingRequestId = 1234L;
        Request existingRequestEntity = new Request(existingRequestId, "title",
                RequestStatus.DONE,
                "description");

        when(requestRepository.findById(existingRequestId)).thenReturn(Optional.of(
                existingRequestEntity));

        assertThrows(InvalidStatusTransitionException.class, () -> {
            requestService.updateRequest(existingRequestId, "another title",
                    RequestStatus.TODO, "another description");
        });
    }

}
