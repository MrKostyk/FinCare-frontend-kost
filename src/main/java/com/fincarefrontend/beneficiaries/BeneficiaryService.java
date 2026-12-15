package com.fincarefrontend.beneficiaries;

import com.fincarefrontend.accounts.Account;
import com.fincarefrontend.api.ApiException;
import com.fincarefrontend.api.BankApi;

import java.util.List;
import java.util.Locale;

public final class BeneficiaryService {

    private final BankApi api;

    public BeneficiaryService(BankApi api) {
        this.api = api;
    }

    public List<Beneficiary> load() throws Exception {
        return api.getList("beneficiaries", Beneficiary.class);
    }

    public Beneficiary save(String normalizedNumber, String nickname) throws Exception {
        try {
            return api.request("POST", "beneficiaries",
                    new CreateBeneficiaryRequest(normalizedNumber, nickname.strip()), Beneficiary.class);
        } catch (ApiException error) {
            if (error.status() == 400 || error.status() == 404 || error.status() == 409)
                return null;
            throw error;
        }
    }

    public String validate(String number, String nickname, List<Account> accounts,
                           List<Beneficiary> recipients, RecipientNumbers numbers) {
        String normalized = normalize(number);
        String name = nickname.strip();

        if (!normalized.matches("[A-Z]{2}[0-9]{2}[A-Z0-9]{11,30}") || name.isBlank() || name.length() > 100) {
            throw new IllegalArgumentException("Check the IBAN and nickname.");
        }

        if (accounts.stream().anyMatch(account -> normalized.equals(account.accountNumber()))) {
            throw new IllegalArgumentException("Use your own account from the list.");
        }

        if (recipients.stream().anyMatch(beneficiary -> normalized.equals(numbers.number(beneficiary.targetAccountId())))) {
            throw new IllegalArgumentException("Recipient already saved.");
        }

        return normalized;
    }

    public static String normalize(String value) {
        return value.replaceAll("(?U)\\s+", "").toUpperCase(Locale.ROOT);
    }

    public record CreateBeneficiaryRequest(String accountNumber, String nickname) {
    }
}
