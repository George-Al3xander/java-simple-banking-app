package io.github.George_Al3xander.account;

import java.math.BigDecimal;

public interface IBankAccount {
    long getId();

    BigDecimal getBalance();

    boolean deposit(BigDecimal amount);

    boolean withdraw(BigDecimal amount);


}
