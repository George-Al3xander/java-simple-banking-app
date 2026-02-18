package io.github.George_Al3xander.account.repository;

import io.github.George_Al3xander.account.BankAccount;
import io.github.George_Al3xander.account.csv.CSVStorage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mockStatic;

class BankAccountRepositoryTest {
    private final static String FILE_PATH = "test.csv";
    private static final List<BankAccount> DEFAULT_DATA = List.of(
            new BankAccount(1, new BigDecimal("545")),
            new BankAccount(2, new BigDecimal("123.6")),
            new BankAccount(3, new BigDecimal("896.345")),
            new BankAccount(4, new BigDecimal("534.734"))
    );

    private IBankAccountRepository repo;
    private MockedStatic<CSVStorage> storageMockStatic;


    @BeforeEach
    void setup() {
        storageMockStatic = mockStatic(CSVStorage.class);
        writeCsvData(DEFAULT_DATA);

    }

    @AfterEach
    void tearDown() {
        repo = null;
        storageMockStatic.close();
    }

    @Nested
    class CreateBankAccount {
        @Test
        void shouldCreateAccount() {
            assertNotNull(repo.createBankAccount());
        }

        @Test
        void shouldCreateAccountsWithUniqueIds() {
            BankAccount a1 = repo.createBankAccount();
            BankAccount a2 = repo.createBankAccount();
            assertNotEquals(a1.getId(), a2.getId());
        }

        @Test
        void shouldNotCreateAccountIfRemoteSaveFails() {
            storageMockStatic.when(() -> CSVStorage.save(eq(FILE_PATH), any(List.class))).thenThrow(IOException.class);
            assertThrows(IllegalStateException.class, () -> repo.createBankAccount());
        }
    }

    @Nested
    class FindBankAccount {
        @Test
        void shouldFindExistingBankAccount() {
            long ID = 65;
            BigDecimal balance = new BigDecimal("1265.55");

            writeCsvData(List.of(new BankAccount(ID, balance)));
            Optional<BankAccount> result = repo.findBankAccountById(ID);

            assertTrue(result.isPresent());
            assertEquals(ID, result.get().getId());
            assertEquals(balance, result.get().getBalance());
        }

        @Test
        void shouldNotFindNonExistingBankAccount() {
            long ID = 100;
            BankAccount[] data = {};
            writeCsvData(List.of(new BankAccount(ID)));

            Optional<BankAccount> result = repo.findBankAccountById(ID + 10);

            assertFalse(result.isPresent());
        }

        @Test
        void shouldFindCreatedBankAccount() {
            BankAccount created = repo.createBankAccount();

            Optional<BankAccount> found = repo.findBankAccountById(created.getId());

            assertTrue(found.isPresent());
            assertNotSame(created, found.get());
        }
    }

    @Nested
    class UpdateBankAccount {
        private static Stream<Arguments> provideOperationData() {
            return Stream.of(
                    Arguments.of(1, "145.6", "4.4", true, "150"),
                    Arguments.of(1, "786.86", "176.253", false, "610.607"),
                    Arguments.of(3, "100", "50", true, "150"),
                    Arguments.of(4, "999999.99", "0.01", true, "1000000.00"),
                    Arguments.of(6, "100", "100", false, "0"),
                    Arguments.of(7, "1000.50", "0.50", false, "1000.00"),
                    Arguments.of(8, "10.333", "0.667", true, "11.000"),
                    Arguments.of(9, "50.555", "20.555", false, "30.000"),
                    Arguments.of(10, "1000000000", "250000000", false, "750000000"),
                    Arguments.of(11, "1000000000", "250000000", true, "1250000000")
            );
        }

        @ParameterizedTest
        @MethodSource("provideOperationData")
        void shouldUpdateCorrectly(long ID, String balanceString, String accumulatorString, boolean isDeposit, String balanceAfterOperationString) {
            writeCsvData(List.of(new BankAccount(ID, new BigDecimal(balanceString))));

            BankAccount account = repo.findBankAccountById(ID).get();
            BigDecimal amount = new BigDecimal(accumulatorString);
            BigDecimal expectedBalance = new BigDecimal(balanceAfterOperationString);

            if (isDeposit) {
                account.deposit(amount);
            } else {
                account.withdraw(amount);
            }

            boolean updateStatus = repo.updateBankAccount(account);
            BankAccount updatedAccount = repo.findBankAccountById(ID).get();

            assertTrue(updateStatus);
            assertEquals(0, expectedBalance.compareTo(updatedAccount.getBalance()));
            assertNotSame(account, updatedAccount);
        }

        @Test
        void shouldThrowErrorOnNonExistingAccount() {
            long ID = 156;
            writeCsvData(
                    List.of(new BankAccount(ID, new BigDecimal("177")))
            );
            assertThrows(IllegalArgumentException.class, () -> repo.updateBankAccount(new BankAccount(ID + 1)));
        }

        @Test
        void shouldNotModifyLocalDataIfRemoteSaveFails() {
            storageMockStatic.when(() -> CSVStorage.save(eq(FILE_PATH), any(List.class))).thenThrow(IOException.class);

            long TARGET_ID = DEFAULT_DATA.get(0).getId();
            BankAccount targetBankAccount = repo.findBankAccountById(TARGET_ID).get();

            BigDecimal depositAmount = BigDecimal.TEN;
            targetBankAccount.deposit(depositAmount);

            boolean updateStatus = repo.updateBankAccount(targetBankAccount);

            assertFalse(updateStatus);

            BankAccount targetBankAccountAfterUpdate = repo.findBankAccountById(TARGET_ID).get();
            assertNotEquals(0, targetBankAccount.getBalance().compareTo(targetBankAccountAfterUpdate.getBalance()));
        }
    }

    @Nested
    class DataPersistence {
        @Test
        void shouldWriteCreatedAccountToFile() {
            int noOfAccountsToCreate = 2;
            List<BankAccount> expectedList = new ArrayList<>(List.copyOf(DEFAULT_DATA));

            for (int i = 0; i < noOfAccountsToCreate; i++) {
                expectedList.add(repo.createBankAccount());
            }

            storageMockStatic.verify(() -> CSVStorage.save(FILE_PATH, expectedList));
        }

        @Test
        void shouldWriteUpdatedAccountToFile() {
            List<BankAccount> expectedList = new ArrayList<>(List.copyOf(DEFAULT_DATA));
            Random random = new Random();
            int min = 0;
            int max = DEFAULT_DATA.size() - 1;
            int randomIndex = random.nextInt(max - min + 1) + min;
            long randomId = DEFAULT_DATA.get(randomIndex).getId();

            BankAccount retrievedAccount = repo.findBankAccountById(randomId).get();
            BigDecimal prevBalance = retrievedAccount.getBalance();

            min = 50;
            max = 150;
            BigDecimal depositAmount = new BigDecimal(random.nextInt(max - min + 1) + min);

            retrievedAccount.deposit(depositAmount);
            repo.updateBankAccount(retrievedAccount);
            expectedList.set(randomIndex, retrievedAccount);

            storageMockStatic.verify(() -> CSVStorage.save(FILE_PATH, expectedList));
        }
    }

    private void writeCsvData(List<BankAccount> data) {
        storageMockStatic.when(() -> CSVStorage.load(FILE_PATH)).thenReturn(data);
        repo = new BankAccountRepository(FILE_PATH);

    }
}
