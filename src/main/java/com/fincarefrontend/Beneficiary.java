package com.fincarefrontend;

public class Beneficiary {
    private long id;
    private long userId;
    private long recipientAccountId;
    private String nickname;
    private String createdAt;
    // Display fields from the related recipient account, not columns in beneficiaries.
    private String accountNumber;
    private Currency currency;

    public Beneficiary() {}

    public Beneficiary(long id, long userId, long recipientAccountId, String nickname, String createdAt, String accountNumber, Currency currency) {
        this.id = id;
        this.userId = userId;
        this.recipientAccountId = recipientAccountId;
        this.nickname = nickname;
        this.createdAt = createdAt;
        this.accountNumber = accountNumber;
        this.currency = currency;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public long getRecipientAccountId() { return recipientAccountId; }
    public void setRecipientAccountId(long recipientAccountId) { this.recipientAccountId = recipientAccountId; }
    public String getNickname() { return nickname; }
    public void setNickname(String nickname) { this.nickname = nickname; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public Currency getCurrency() { return currency; }
    public void setCurrency(Currency currency) { this.currency = currency; }
    @Override public String toString() { return (nickname == null ? "Recipient" : nickname) + (accountNumber == null ? "" : " | " + accountNumber); }
}
