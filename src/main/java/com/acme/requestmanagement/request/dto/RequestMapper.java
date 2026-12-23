package com.acme.requestmanagement.request.dto;

import com.acme.requestmanagement.request.Request;

public class RequestMapper {
    public static RequestResponseDto toDto(Request request) {
        return new RequestResponseDto(request.getId(), request.getTitle(), request.getStatus(),
                request.getDescription());
    }

    public static Request toEntity(CreateRequestDto request) {
        return new Request(request.title(), request.description());
    }
}
