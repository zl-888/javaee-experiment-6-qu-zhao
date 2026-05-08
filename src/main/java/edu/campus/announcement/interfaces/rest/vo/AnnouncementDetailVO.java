package edu.campus.announcement.interfaces.rest.vo;

public record AnnouncementDetailVO(
        Long id,
        String title,
        String content,
        String audience,
        String publishedAt
) {
}
