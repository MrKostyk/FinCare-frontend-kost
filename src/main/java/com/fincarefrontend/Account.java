package com.fincarefrontend;
import java.math.BigDecimal;

public class Account {
    private long id;
    private long userId;
    private String accountNumber;
    private Currency currency;
    private BigDecimal balance;
    private String status;
    private String createdAt;

    public Account() {}

    public Account(long id, long userId, String accountNumber, Currency currency, BigDecimal balance, String status, String createdAt) {
        this.id = id;
        this.userId = userId;
        this.accountNumber = accountNumber;
        this.currency = currency;
        this.balance = balance;
        this.status = status;
        this.createdAt = createdAt;
    }

    public long getId() { return id; }
    public void setId(long id) { this.id = id; }
    public long getUserId() { return userId; }
    public void setUserId(long userId) { this.userId = userId; }
    public String getAccountNumber() { return accountNumber; }
    public void setAccountNumber(String accountNumber) { this.accountNumber = accountNumber; }
    public Currency getCurrency() { return currency; }
    public void setCurrency(Currency currency) { this.currency = currency; }
    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    @Override public String toString() { return (currency == null ? "Account" : currency.toString()) + (accountNumber == null ? "" : " | " + accountNumber); }
}
