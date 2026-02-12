package io.github.George_Al3xander.account;

import java.math.BigDecimal;

public class BankAccount implements IBankAccount {
    private BigDecimal balance;
    private final long id;

    public BankAccount(long id, BigDecimal balance) {
        this.id = id;
        this.balance = balance;
    }

    public BankAccount(long id) {
        this(id, BigDecimal.ZERO);
    }

    public BankAccount(BankAccount old) {
        this(old.id, old.balance);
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

    public long getId() {
        return id;
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (!(obj instanceof BankAccount)) return false;

        return id == ((BankAccount) obj).id;
    }

    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }
}
