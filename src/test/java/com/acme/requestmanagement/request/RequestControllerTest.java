package com.acme.requestmanagement.request;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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

import com.acme.requestmanagement.request.dto.CreateRequestDto;
import com.acme.requestmanagement.request.dto.UpdateRequestDto;
import com.acme.requestmanagement.request.exception.InvalidStatusTransitionException;

import jakarta.persistence.EntityNotFoundException;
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
        void createRequest_requestWithMandatoryFieldsValuedReturns201() throws Exception {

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
        void createRequest_requestWithoutTitleReturn400() throws Exception {

                CreateRequestDto requestWithNullTitle = new CreateRequestDto(null, "description");

                mock.perform(post("/requests").content(objectMapper.writeValueAsString(requestWithNullTitle))
                                .contentType(MediaType.APPLICATION_JSON))
                                .andExpect(status().isBadRequest());

                CreateRequestDto requestWithBlankTitle = new CreateRequestDto("", "description");
                mock.perform(post("/requests").content(objectMapper.writeValueAsString(requestWithBlankTitle))
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isBadRequest());

        }

        @Test
        void updateRequest_unexistingIdReturns404() throws Exception {
                String updatedTitle = "new title";
                String updatedDescription = "updated descrption";
                RequestStatus updatedStatus = RequestStatus.IN_PROGRESS;
                UpdateRequestDto updateRequest = new UpdateRequestDto(updatedTitle, updatedStatus, updatedDescription);

                when(mockRequestService.updateRequest(any(), any(), any(), any()))
                                .thenThrow(EntityNotFoundException.class);

                mock.perform(put("/requests/1234").content(objectMapper.writeValueAsString(updateRequest))
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isNotFound());

        }

        @Test
        void updateRequest_statusRollbackReturns409() throws Exception {

                UpdateRequestDto updateRequest = new UpdateRequestDto("any title", RequestStatus.TODO,
                                "any description");

                when(mockRequestService.updateRequest(any(), any(), any(), any()))
                                .thenThrow(InvalidStatusTransitionException.class);

                mock.perform(put("/requests/1234").content(objectMapper.writeValueAsString(updateRequest))
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isConflict());
        }

        @Test
        void updateRequest_emptyingTitleReturns400() throws Exception {
                UpdateRequestDto updateRequestEmptyingTitle = new UpdateRequestDto(null, RequestStatus.TODO,
                                "another description");
                mock.perform(put("/requests/1234").content(objectMapper.writeValueAsString(updateRequestEmptyingTitle))
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isBadRequest());
        }

        @Test
        void updateRequest_whenEverythingsCorrectReturns201() throws Exception {

                UpdateRequestDto updateRequest = new UpdateRequestDto("another title", RequestStatus.IN_PROGRESS,
                                "another description");

                mock.perform(put("/requests/1234").content(objectMapper.writeValueAsString(updateRequest))
                                .contentType(MediaType.APPLICATION_JSON)).andExpect(status().isNoContent());

        }

}
