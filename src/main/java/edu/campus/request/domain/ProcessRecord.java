package edu.campus.request.domain;

import java.time.LocalDateTime;

public record ProcessRecord(
        String action,
        String comment,
        LocalDateTime processedAt
) {
}
