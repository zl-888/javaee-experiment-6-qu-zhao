package edu.campus.announcement.interfaces.rest.vo;

public record AnnouncementSummaryVO(
        Long id,
        String title,
        String audience,
        String publishedAt
) {
}
