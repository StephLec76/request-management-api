package com.acme.requestmanagement.request;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import jakarta.validation.Valid;

@Service
@Validated
public class RequestService {

    @Autowired
    private RequestRepository requestRepository;

    public List<Request> getAll() {
        return this.requestRepository.findAll();
    }

    public Request createRequest(@Valid Request request) {
        return this.requestRepository.save(request);
    }

}
