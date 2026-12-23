package com.acme.requestmanagement.request;

import java.util.ArrayList;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.acme.requestmanagement.request.dto.CreateRequestDto;
import com.acme.requestmanagement.request.dto.RequestMapper;
import com.acme.requestmanagement.request.dto.RequestResponseDto;

import jakarta.validation.Valid;

@RestController
public class RequestController {

    @Autowired
    private RequestService requestService;

    @GetMapping("/requests")
    public List<RequestResponseDto> getAll() {

        List<RequestResponseDto> requestList = new ArrayList<RequestResponseDto>();
        for (Request requestEntity : requestService.getAll()) {
            requestList.add(RequestMapper.toDto(requestEntity));

        }
        return requestList;
    }

    @PostMapping("/requests")
    @ResponseBody
    @ResponseStatus(HttpStatus.CREATED)
    public RequestResponseDto createRequest(@Valid @RequestBody CreateRequestDto request) {

        return RequestMapper.toDto(requestService.createRequest(RequestMapper.toEntity(request)));
    }

}
