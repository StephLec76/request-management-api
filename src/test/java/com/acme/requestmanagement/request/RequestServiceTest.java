package com.acme.requestmanagement.request;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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

}
