package com.fincarefrontend.audits;

import java.time.Instant;

public record Audit(
        Long id,
        Long userId,
        String action,
        String entityType,
        Long entityId,
        String description,
        Instant createdAt
) {
}
