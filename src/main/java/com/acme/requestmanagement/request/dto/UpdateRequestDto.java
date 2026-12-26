package com.acme.requestmanagement.request.dto;

import com.acme.requestmanagement.request.RequestStatus;

import jakarta.validation.constraints.NotEmpty;

public record UpdateRequestDto(
                @NotEmpty String title,
                RequestStatus status,
                String description) {

}
