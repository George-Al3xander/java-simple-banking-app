package io.github.George_Al3xander.account.repository;

import io.github.George_Al3xander.account.BankAccount;

import java.util.Optional;

public interface IBankAccountRepository {
    BankAccount createBankAccount();

    Optional<BankAccount> findBankAccountById(long id);

    boolean updateBankAccount(BankAccount newAccount);
}
