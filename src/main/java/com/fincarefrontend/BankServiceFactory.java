package com.fincarefrontend;

public enum BankServiceFactory {
    INSTANCE;

    private final BankService bankService = new EmptyBankService();

    public BankService getBankService() {
        return bankService;
    }
}
