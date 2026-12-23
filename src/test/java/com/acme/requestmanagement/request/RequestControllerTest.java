package com.acme.requestmanagement.request;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import tools.jackson.databind.ObjectMapper;

@WebMvcTest(RequestController.class)
public class RequestControllerTest {

        @Autowired
        MockMvc mock;

        @Autowired
        ObjectMapper objectMapper;

        @MockitoBean
        RequestService mockRequestService;

        @Test
        void getAll_returnAllRequests() throws Exception {
                List<Request> fakeRequestsList = new ArrayList<Request>();
                fakeRequestsList.add(new Request("title1", RequestStatus.DONE, "description1"));
                fakeRequestsList.add(new Request("title2", RequestStatus.IN_PROGRESS, "description2"));
                fakeRequestsList.add(new Request("title3", RequestStatus.TODO, "description3"));

                when(mockRequestService.getAll()).thenReturn(fakeRequestsList);

                mock.perform(get("/requests"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.length()").value(3))
                                .andExpect(jsonPath("$[0].title").value("title1"))
                                .andExpect(jsonPath("$[0].status").value(RequestStatus.DONE.toString()))
                                .andExpect(jsonPath("$[0].description").value("description1"));

        }

        @Test
        void createRequest_requestWithMandatoryFieldsValuedIsPersisted() throws Exception {

                Request request = new Request("title", RequestStatus.TODO, "description");

                when(mockRequestService.createRequest(any())).thenReturn(request);

                mock.perform(post("/requests").content(objectMapper.writeValueAsString(request))
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.status").value(RequestStatus.TODO.toString()))
                                .andExpect(jsonPath("$.title").value("title"))
                                .andExpect(jsonPath("$.description").value("description"));

        }

        @Test
        void createRequest_requestWithoutTitleFails() throws Exception {

                Request requestWithNullTitle = new Request(null, RequestStatus.TODO, "description");

                mock.perform(post("/requests").content(objectMapper.writeValueAsString(requestWithNullTitle))
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isBadRequest());

                Request requestWithBlankTitle = new Request("", RequestStatus.TODO, "description");
                mock.perform(post("/requests").content(objectMapper.writeValueAsString(requestWithBlankTitle))
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isBadRequest());

        }

}
