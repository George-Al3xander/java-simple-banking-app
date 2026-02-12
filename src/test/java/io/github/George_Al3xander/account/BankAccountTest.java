package io.github.George_Al3xander.account;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

public class BankAccountTest {
    private BankAccount account;

    private static final int ACCOUNT_ID = 12;

    @BeforeEach
    public void setup() {
        account = new BankAccount(ACCOUNT_ID);
    }

    @AfterEach
    public void teardown() {
        account = null;
    }

    @Test
    void shouldAssignCorrectId() {
        BankAccount newBankAccount = new BankAccount(ACCOUNT_ID);
        assertEquals(ACCOUNT_ID, newBankAccount.getId());
    }

    @Nested
    class Constructor {
        @Test
        void shouldAssignCorrectId() {
            BankAccount newBankAccount = new BankAccount(ACCOUNT_ID);
            assertEquals(ACCOUNT_ID, newBankAccount.getId());
            assertEquals(BigDecimal.ZERO, newBankAccount.getBalance());
        }

        @Test
        void shouldAssignCorrectIdAndBalance() {
            long ID = 123;
            BigDecimal balance = new BigDecimal("125");
            BankAccount newBankAccount = new BankAccount(ID, balance);

            assertEquals(ID, newBankAccount.getId());
            assertEquals(balance, newBankAccount.getBalance());
        }

        @Test
        void shouldCloneCorrectly() {
            long ID = 100;
            BigDecimal balance = new BigDecimal("356.6");
            BankAccount original = new BankAccount(ID, balance);
            BankAccount clone = new BankAccount(original);

            assertNotSame(original, clone);

            assertEquals(original.getId(), clone.getId());
            assertEquals(original.getBalance(), clone.getBalance());
        }
    }

    @Nested
    class Deposit {
        @ParameterizedTest
        @CsvSource({
                "65.6, 14.4, 80.0, true",
                "45, 0, 45, false",
                "10, 15, 25, true",
                "0, 20, 20, true",
                "20, 0, 20, false",
                "50, -10, 50, false",
                "0, -5, 0, false",
                "10.25, 0.75, 11.00, true",
                "1000000, 250000, 1250000, true",
                "0, 0, 0, false",
                "0.01, 0.01, 0.02, true"
        })
        void shouldDepositCorrectlyWithBigDecimalArguments(String a, String b, String expected, boolean expectedStatus) {
            account.deposit(new BigDecimal(a));
            boolean finalOperationStatus = account.deposit(new BigDecimal(b));
            assertEquals(expectedStatus, finalOperationStatus);
            assertEquals(0, new BigDecimal(expected).compareTo(account.getBalance()));
        }
    }

    @Nested
    class Withdraw {
        @ParameterizedTest
        @CsvSource({
                "100, 30, 70, true",
                "100, 100, 0, true",
                "100, 0, 100, true",
                "100, 150, 100, false",
                "0, 10, 0, false",
                "50.5, 20.5, 30.0, true",
                "0, 0, 0, true",
                "10, -5, 15, true",
                "1000000, 1, 999999, true"
        })
        void shouldWithdrawCorrectly(String a, String b, String expected, boolean expectedStatus) {
            account.deposit(new BigDecimal(a));
            boolean finalOperationStatus = account.withdraw(new BigDecimal(b));
            assertEquals(expectedStatus, finalOperationStatus);
            assertEquals(0, new BigDecimal(expected).compareTo(account.getBalance()));
        }
    }

    @Nested
    class Comparison {
        @Test
        void shouldCompareCorrectly() {
            long ID = 1;

            BankAccount account1 = new BankAccount(ID);
            BankAccount account2 = new BankAccount(ID);

            assertEquals(account1, account2);

            account1.deposit(BigDecimal.ONE);
            account2.deposit(BigDecimal.TEN);

            assertEquals(account1, account2);
        }

        @Test
        void shouldGenerateCorrectHashCodes() {
            long ID = 1;

            BankAccount account1 = new BankAccount(ID);
            BankAccount account2 = new BankAccount(ID);
            assertTrue(account1.equals(account2) && account2.equals(account1));
            assertEquals(account1.hashCode(), account2.hashCode());
        }
    }


}
