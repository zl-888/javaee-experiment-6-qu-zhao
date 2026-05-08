package edu.campus.announcement.interfaces.rest.vo;

import java.util.List;

public record AnnouncementPageVO(
        List<AnnouncementSummaryVO> items,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
}
