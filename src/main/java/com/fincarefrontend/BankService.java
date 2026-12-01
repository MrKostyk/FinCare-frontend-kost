package com.fincarefrontend;

import java.math.BigDecimal;
import java.util.List;

// Frontend contract based on FinCare-backend2/ideaAssets/ER.png and UML.jpg.
// Architecture: PAZ1c lectures 2–4 and 7 (JavaFX, MVC, interfaces, REST).
// Implementation assisted by ChatGPT; no external source code copied.
// This is not a definition of existing HTTP endpoints.
// A future REST implementation maps JSON responses to these Java models.
// Authentication, authorization, exchange rates and balance updates belong to the server.
// Passwords are request inputs only; User does not expose password_hash.
public interface BankService {
    User login(String email, String password);
    void register(String firstName, String lastName, String email, String password);
    void logout();
    List<Account> accounts();
    List<Transfer> transfers();
    List<Beneficiary> beneficiaries();
    void openAccount(Currency currency);
    void setAccountStatus(long id, String status);
    void closeAccount(long id);
    void addBeneficiary(String accountNumber, String nickname);
    void removeBeneficiary(long id);
    // Return the destination amount supplied by the backend, not a fixed local rate.
    BigDecimal quote(long senderId, long recipientId, BigDecimal amount);
    void transfer(long senderId, long recipientId, BigDecimal amount, String reference);
    void deleteProfile();
    List<User> users();
}
