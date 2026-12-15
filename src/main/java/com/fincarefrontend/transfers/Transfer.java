package com.fincarefrontend.transfers;

import java.math.BigDecimal;
import java.time.Instant;

public record Transfer(
        Long id,
        Type type,
        Long senderAccountId,
        Long recipientAccountId,
        BigDecimal sourceAmount,
        BigDecimal destinationAmount,
        BigDecimal exchangeRate,
        Status status,
        String failureMessage,
        String referenceMessage,
        Instant createdAt
) {

    public enum Type {
        DEPOSIT,
        TRANSFER
    }

    public enum Status {
        COMPLETED,
        FAILED,
        PENDING
    }

    public boolean completed() {
        return status == Status.COMPLETED;
    }

    public boolean deposit() {
        return type == Type.DEPOSIT;
    }
}
