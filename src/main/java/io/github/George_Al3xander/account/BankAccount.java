package io.github.George_Al3xander.account;

import java.math.BigDecimal;

public class BankAccount implements IBankAccount {
    private BigDecimal balance = BigDecimal.ZERO;
    private final long accountId;

    public BankAccount(long id) {
        accountId = id;
    }

    public boolean deposit(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }

        balance = balance.add(amount);
        return true;
    }

    public boolean withdraw(BigDecimal amount) {
        if (balance.compareTo(amount) < 0) {
            return false;
        }

        balance = balance.subtract(amount);
        return true;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public long getAccountId() {
        return accountId;
    }
}
