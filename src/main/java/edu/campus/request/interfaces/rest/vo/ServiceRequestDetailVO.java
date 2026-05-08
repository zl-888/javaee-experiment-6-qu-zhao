package edu.campus.request.interfaces.rest.vo;

import java.util.List;

public record ServiceRequestDetailVO(
        Long id,
        String itemType,
        String content,
        String currentStatus,
        List<String> attachments,
        List<ProcessRecordVO> processRecords
) {
}
