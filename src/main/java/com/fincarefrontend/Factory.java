package com.fincarefrontend;

import com.fincarefrontend.accounts.AccountService;
import com.fincarefrontend.api.BankApi;
import com.fincarefrontend.audits.AuditService;
import com.fincarefrontend.beneficiaries.BeneficiaryService;
import com.fincarefrontend.transfers.TransferService;
import com.fincarefrontend.users.AdminAccountService;
import com.fincarefrontend.users.AuthService;
import com.fincarefrontend.users.UserService;

public enum Factory {
    INSTANCE;

    private final BankApi api = new BankApi();

    private final AccountService accountService = new AccountService(api);
    private final AuthService authService = new AuthService(api);
    private final UserService userService = new UserService(api);
    private final TransferService transferService = new TransferService(api);
    private final BeneficiaryService beneficiaryService = new BeneficiaryService(api);
    private final AuditService auditService = new AuditService(api);
    private final AdminAccountService adminAccountService = new AdminAccountService(accountService, auditService);

    public BankApi getApi() {
        return api;
    }

    public AccountService getAccountService() {
        return accountService;
    }

    public AuthService getAuthService() {
        return authService;
    }

    public UserService getUserService() {
        return userService;
    }

    public TransferService getTransferService() {
        return transferService;
    }

    public BeneficiaryService getBeneficiaryService() {
        return beneficiaryService;
    }

    public AuditService getAuditService() {
        return auditService;
    }

    public AdminAccountService getAdminAccountService() {
        return adminAccountService;
    }
}
