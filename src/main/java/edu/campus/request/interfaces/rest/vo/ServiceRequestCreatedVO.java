package edu.campus.request.interfaces.rest.vo;

public record ServiceRequestCreatedVO(
        Long id,
        String currentStatus,
        String message
) {
}
