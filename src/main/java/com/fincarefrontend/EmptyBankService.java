package com.fincarefrontend;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class EmptyBankService implements BankService {
    private IllegalStateException unavailable() {
        return new IllegalStateException("Bank service is not connected.");
    }

    @Override public User login(String email, String password) { throw unavailable(); }
    @Override public void register(String firstName, String lastName, String email, String password) { throw unavailable(); }
    @Override public void logout() { }
    @Override public List<Account> accounts() { return new ArrayList<>(); }
    @Override public List<Transfer> transfers() { return new ArrayList<>(); }
    @Override public List<Beneficiary> beneficiaries() { return new ArrayList<>(); }
    @Override public List<User> users() { throw unavailable(); }
    @Override public void openAccount(Currency currency) { throw unavailable(); }
    @Override public void setAccountStatus(long id, String status) { throw unavailable(); }
    @Override public void closeAccount(long id) { throw unavailable(); }
    @Override public void addBeneficiary(String accountNumber, String nickname) { throw unavailable(); }
    @Override public void removeBeneficiary(long id) { throw unavailable(); }
    @Override public BigDecimal quote(long senderId, long recipientId, BigDecimal amount) { throw unavailable(); }
    @Override public void transfer(long senderId, long recipientId, BigDecimal amount, String reference) { throw unavailable(); }
    @Override public void deleteProfile() { throw unavailable(); }
}
