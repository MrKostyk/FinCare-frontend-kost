package com.fincarefrontend;

import com.fincarefrontend.api.BankApi;
import com.fincarefrontend.accounts.AccountDao;
import com.fincarefrontend.accounts.HttpAccountDao;
import com.fincarefrontend.beneficiaries.BeneficiaryDao;
import com.fincarefrontend.beneficiaries.HttpBeneficiaryDao;
import com.fincarefrontend.transfers.HttpTransferDao;
import com.fincarefrontend.transfers.TransferDao;
import com.fincarefrontend.users.AuthDao;
import com.fincarefrontend.users.HttpAuthDao;
import com.fincarefrontend.users.HttpUserDao;
import com.fincarefrontend.users.UserDao;

public enum Factory {
    INSTANCE;

    private final BankApi api = new BankApi();
    private final AccountDao accountDao = new HttpAccountDao(api);
    private final AuthDao authDao = new HttpAuthDao(api);
    private final UserDao userDao = new HttpUserDao(api);
    private final TransferDao transferDao = new HttpTransferDao(api);
    private final BeneficiaryDao beneficiaryDao = new HttpBeneficiaryDao(api);

    public BankApi getApi() {
        return api;
    }

    public AccountDao getAccountDao() {
        return accountDao;
    }

    public AuthDao getAuthDao() {
        return authDao;
    }

    public UserDao getUserDao() {
        return userDao;
    }

    public TransferDao getTransferDao() {
        return transferDao;
    }

    public BeneficiaryDao getBeneficiaryDao() {
        return beneficiaryDao;
    }
}
