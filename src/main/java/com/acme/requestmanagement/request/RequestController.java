package com.acme.requestmanagement.request;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
public class RequestController {

    @Autowired
    private RequestService requestService;

    @GetMapping("/requests")
    public List<Request> getAll() {
        return requestService.getAll();
    }

    @PostMapping("/requests")
    @ResponseBody
    @ResponseStatus(HttpStatus.CREATED)
    public Request createRequest(@Valid @RequestBody Request request) {

        return requestService.createRequest(request);
    }

}
