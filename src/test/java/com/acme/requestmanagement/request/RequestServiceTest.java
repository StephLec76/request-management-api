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
        list.add(new Request("title 1", "status 1", "description 1"));
        list.add(new Request("title 2", "status 2", "description 2"));
        list.add(new Request("title 3", "status 3", "description 3"));
        when(requestRepository.findAll()).thenReturn(list);

        List<Request> returnedList = this.requestService.getAll();

        assertEquals(3, returnedList.size());
        Request secondRequest = list.get(1);
        assertEquals("title 2", secondRequest.getTitle());
        assertEquals("status 2", secondRequest.getStatus());
        assertEquals("description 2", secondRequest.getDescription());

    }

}
