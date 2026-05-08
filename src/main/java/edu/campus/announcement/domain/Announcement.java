package edu.campus.announcement.domain;

import java.time.LocalDateTime;

public record Announcement(
        Long id,
        String title,
        String content,
        String audience,
        LocalDateTime publishedAt
) {
}
