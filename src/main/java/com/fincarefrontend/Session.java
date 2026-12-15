package com.fincarefrontend;

import com.fincarefrontend.accounts.Account;
import com.fincarefrontend.beneficiaries.Beneficiary;
import com.fincarefrontend.beneficiaries.RecipientNumbers;
import com.fincarefrontend.transfers.Transfer;
import com.fincarefrontend.users.User;

import java.util.List;

public final class Session {

    public User user;
    public Account account;
    public List<Account> accounts = List.of();
    public List<Beneficiary> recipients = List.of();
    public List<Transfer> transfers = List.of();
    public final RecipientNumbers numbers = new RecipientNumbers();

    public void clear() {
        user = null;
        account = null;
        accounts = List.of();
        recipients = List.of();
        transfers = List.of();
        numbers.clear();
    }
}
