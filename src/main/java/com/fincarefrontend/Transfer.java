package com.fincarefrontend;
import java.math.BigDecimal;

public class Transfer {
    private long id;
    private String type;
    private long senderAccountId;
    private long recipientAccountId;
    private BigDecimal sourceAmount;
    private BigDecimal destinationAmount;
    private BigDecimal appliedExchangeRate;
    private String status;
    private String referenceMessage;
    private String createdAt;
    // Display fields: resolved from the sender and recipient accounts by the future API adapter.
    private Currency sourceCurrency;
    private Currency destinationCurrency;

    public Transfer() {}

    public Transfer(long id, String type, long senderAccountId, long recipientAccountId, BigDecimal sourceAmount, BigDecimal destinationAmount, BigDecimal appliedExchangeRate, String status, String referenceMessage, String createdAt, Currency sourceCurrency, Currency destinationCurrency) {
        this.id = id;
        this.type = type;
        this.senderAccountId = senderAccountId;
        this.recipientAccountId = recipientAccountId;
        this.sourceAmount = sourceAmount;
        this.destinationAmount = destinationAmount;
        this.appliedExchangeRate = appliedExchangeRate;
        this.status = status;
        this.referenceMessage = referenceMessage;
        this.createdAt = createdAt;
        this.sourceCurrency = sourceCurrency;
        this.destinationCurrency = destinationCurrency;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public long getSenderAccountId() { return senderAccountId; }
    public void setSenderAccountId(long senderAccountId) { this.senderAccountId = senderAccountId; }
    public long getRecipientAccountId() { return recipientAccountId; }
    public void setRecipientAccountId(long recipientAccountId) { this.recipientAccountId = recipientAccountId; }
    public BigDecimal getSourceAmount() { return sourceAmount; }
    public void setSourceAmount(BigDecimal sourceAmount) { this.sourceAmount = sourceAmount; }
    public BigDecimal getDestinationAmount() { return destinationAmount; }
    public void setDestinationAmount(BigDecimal destinationAmount) { this.destinationAmount = destinationAmount; }
    public BigDecimal getAppliedExchangeRate() { return appliedExchangeRate; }
    public void setAppliedExchangeRate(BigDecimal appliedExchangeRate) { this.appliedExchangeRate = appliedExchangeRate; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getReferenceMessage() { return referenceMessage; }
    public void setReferenceMessage(String referenceMessage) { this.referenceMessage = referenceMessage; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public Currency getSourceCurrency() { return sourceCurrency; }
    public void setSourceCurrency(Currency sourceCurrency) { this.sourceCurrency = sourceCurrency; }
    public Currency getDestinationCurrency() { return destinationCurrency; }
    public void setDestinationCurrency(Currency destinationCurrency) { this.destinationCurrency = destinationCurrency; }
}
