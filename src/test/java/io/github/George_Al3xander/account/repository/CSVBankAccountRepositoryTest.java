package io.github.George_Al3xander.account.repository;

import io.github.George_Al3xander.account.BankAccount;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class CSVBankAccountRepositoryTest {

    private static final String CSV_DELIMITER = CSVBankAccountRepository.CSV_DELIMITER;
    private static final Charset FILE_CHARSET = CSVBankAccountRepository.FILE_CHARSET;

    private static final String[] DEFAULT_DATA = {
            "1" + CSV_DELIMITER + "545",
            "2" + CSV_DELIMITER + "123.6",
            "3" + CSV_DELIMITER + "896.345",
            "4" + CSV_DELIMITER + "534.734"
    };

    @TempDir
    File tempDir;

    private File csvFile;
    private IBankAccountRepository repo;

    @BeforeEach
    void setup() {
        writeCsvData(DEFAULT_DATA);
    }

    @AfterEach
    void tearDown() {
        repo = null;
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
    }

    @Nested
    class FindBankAccount {
        @Test
        void shouldFindExistingBankAccount() {
            long id = 65;
            BigDecimal balance = new BigDecimal("1265.55");

            writeCsvData(new String[]{
                    id + CSV_DELIMITER + balance.toPlainString()
            });

            Optional<BankAccount> result = repo.findBankAccountById(id);

            assertTrue(result.isPresent());
            assertEquals(id, result.get().getId());
            assertEquals(balance, result.get().getBalance());
        }

        @Test
        void shouldNotFindNonExistingBankAccount() {
            writeCsvData(new String[]{
                    "100" + CSV_DELIMITER + "999"
            });

            Optional<BankAccount> result = repo.findBankAccountById(67);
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
            writeCsvData(new String[]{ID + CSV_DELIMITER + balanceString});

            BankAccount account = repo.findBankAccountById(ID).get();
            BigDecimal amount = new BigDecimal(accumulatorString);
            BigDecimal expectedBalance = new BigDecimal(balanceAfterOperationString);

            if (isDeposit) {
                account.deposit(amount);
            } else {
                account.withdraw(amount);
            }

            boolean updateStatus = repo.update(account);
            BankAccount updatedAccount = repo.findBankAccountById(ID).get();

            assertTrue(updateStatus);
            assertEquals(0, expectedBalance.compareTo(updatedAccount.getBalance()));
            assertNotSame(account, updatedAccount);
        }

        @Test
        void shouldThrowErrorOnNonExistingAccount() {
            long ID = 156;
            writeCsvData(new String[]{ID + CSV_DELIMITER + "156"});
            assertThrows(IllegalArgumentException.class, () -> repo.update(new BankAccount(ID + 1)));
        }
    }

    @Nested
    class DataPersistence {
        @Test
        void shouldWriteCreatedAccountToFile() {
            int prevSize = DEFAULT_DATA.length;
            int noOfAccountsToCreate = 2;

            for (int i = 0; i < noOfAccountsToCreate; i++) {
                repo.createBankAccount();
            }

            repo = new CSVBankAccountRepository(csvFile.getAbsolutePath());

            try (CSVParser parser = CSVParser.parse(csvFile, FILE_CHARSET, CSVBankAccountRepository.CSV_READ_FORMAT)) {
                List<CSVRecord> list = parser.getRecords();
                assertEquals(prevSize + noOfAccountsToCreate, list.size());
            } catch (IOException e) {
            }
        }

        @Test
        void shouldWriteUpdatedAccountToFile() {
            Random random = new Random();
            int min = 0;
            int max = DEFAULT_DATA.length - 1;

            int randomDefaultItemNumber = random.nextInt(max - min + 1) + min;
            long randomId = Long.parseLong(String.valueOf(DEFAULT_DATA[randomDefaultItemNumber].charAt(0)));

            BankAccount retrievedAccount = repo.findBankAccountById(randomId).get();
            BigDecimal prevBalance = retrievedAccount.getBalance();

            min = 50;
            max = 150;
            BigDecimal depositAmount = new BigDecimal(random.nextInt(max - min + 1) + min);
            BigDecimal expectedBalance = prevBalance.add(depositAmount);


            retrievedAccount.deposit(depositAmount);
            repo.update(retrievedAccount);

            repo = new CSVBankAccountRepository(csvFile.getAbsolutePath());

            boolean match = false;
            try (CSVParser parser = CSVParser.parse(csvFile, FILE_CHARSET, CSVBankAccountRepository.CSV_READ_FORMAT)) {
                List<CSVRecord> list = parser.getRecords();
                assertEquals(DEFAULT_DATA.length, list.size());

                for (CSVRecord rec : list) {
                    long recId = Long.parseLong(rec.get(CSVBankAccountRepository.CSV_HEADER.ID));
                    BigDecimal recBalance = new BigDecimal(rec.get(CSVBankAccountRepository.CSV_HEADER.BALANCE));

                    match = recId == randomId && recBalance.compareTo(expectedBalance) == 0;
                    if (match) break;
                }

                assertTrue(match);
            } catch (IOException e) {
            }
        }
    }

    private void writeCsvData(String[] data) {
        csvFile = new File(tempDir, "test.csv");
        writeCsvData(csvFile, data);
        repo = new CSVBankAccountRepository(csvFile.getAbsolutePath());
    }

    private void writeCsvData(File file, String[] data) {
        try (
                BufferedWriter writer = Files.newBufferedWriter(
                        file.toPath(),
                        CSVBankAccountRepository.FILE_CHARSET,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING
                );
                CSVPrinter printer = new CSVPrinter(writer, CSVBankAccountRepository.CSV_WRITE_FORMAT)
        ) {
            for (String line : data) {
                printer.printRecord((Object[]) line.split(CSV_DELIMITER));
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
