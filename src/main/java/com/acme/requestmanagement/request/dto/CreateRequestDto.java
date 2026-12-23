package com.acme.requestmanagement.request.dto;

import jakarta.validation.constraints.NotEmpty;

public record CreateRequestDto(

        @NotEmpty String title,
        String description) {

}
