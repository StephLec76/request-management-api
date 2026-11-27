package com.acme.requestmanagement.request;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RequestController {

    @Autowired
    private RequestService requestService;

    @GetMapping("/requests")
    public List<Request> getAll() {
        return requestService.getAll();
    }

}
