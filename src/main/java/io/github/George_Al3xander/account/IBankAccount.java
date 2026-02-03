package io.github.George_Al3xander.account;

import java.math.BigDecimal;

public interface IBankAccount {
    BigDecimal getBalance();

    long getAccountId();

    boolean deposit(BigDecimal amount);

    boolean withdraw(BigDecimal amount);


}
