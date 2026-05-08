package edu.campus.request.interfaces.rest.vo;

public record ProcessRecordVO(
        String action,
        String comment,
        String processedAt
) {
}
