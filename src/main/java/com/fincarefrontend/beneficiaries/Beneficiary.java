package com.fincarefrontend.beneficiaries;

import java.time.Instant;

public record Beneficiary(
        Long id,
        Long targetAccountId,
        String nickname,
        String currency,
        Instant createdAt
) {
}
