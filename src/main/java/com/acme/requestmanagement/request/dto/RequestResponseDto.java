package com.acme.requestmanagement.request.dto;

import com.acme.requestmanagement.request.RequestStatus;

public record RequestResponseDto(
                Long id,
                String title,
                RequestStatus status,
                String description) {
}
