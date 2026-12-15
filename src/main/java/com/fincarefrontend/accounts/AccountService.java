package com.fincarefrontend.accounts;

import com.fincarefrontend.api.BankApi;

import java.util.List;

public final class AccountService {

    private final BankApi api;

    public AccountService(BankApi api) {
        this.api = api;
    }

    public List<Account> load() throws Exception {
        return api.getList("accounts", Account.class);
    }

    public Account open(Account.Currency currency) throws Exception {
        return api.request("POST", "accounts", new CreateAccountRequest(currency), Account.class);
    }

    public Account close(long accountId) throws Exception {
        return api.request("PATCH", "accounts/" + accountId + "/close", null, Account.class);
    }

    public Account activate(long accountId) throws Exception {
        return api.request("PATCH", "accounts/" + accountId + "/activate", null, Account.class);
    }

    public Account freeze(long accountId) throws Exception {
        return api.request("PATCH", "accounts/" + accountId + "/freeze", null, Account.class);
    }

    public record CreateAccountRequest(Account.Currency currency) {
    }
}
