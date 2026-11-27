package com.acme.requestmanagement.request;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(RequestController.class)
public class RequestControllerTest {

    @Autowired
    private MockMvc mock;

    @MockitoBean
    private RequestService mockRequestService;

    @Test
    void getAll_returnAllRequests() throws Exception {
        List<Request> fakeRequestsList = new ArrayList<Request>();
        fakeRequestsList.add(new Request("title1", "status1", "description1"));
        fakeRequestsList.add(new Request("title2", "status2", "description2"));
        fakeRequestsList.add(new Request("title3", "status3", "description3"));

        when(mockRequestService.getAll()).thenReturn(fakeRequestsList);

        mock.perform(get("/requests"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].title").value("title1"))
                .andExpect(jsonPath("$[0].status").value("status1"))
                .andExpect(jsonPath("$[0].description").value("description1"));

    }

}
