package io.github.George_Al3xander.account.repository;

import io.github.George_Al3xander.account.BankAccount;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;

public class CSVBankAccountRepository implements IBankAccountRepository {
    public static final CSVFormat CSV_READ_FORMAT;
    public static final CSVFormat CSV_WRITE_FORMAT;
    public static final String CSV_DELIMITER;

    public static final Charset FILE_CHARSET;

    public enum CSV_HEADER {
        ID,
        BALANCE
    }

    static {
        FILE_CHARSET = StandardCharsets.UTF_8;

        CSV_READ_FORMAT = CSVFormat.DEFAULT.builder()
                .setHeader(CSV_HEADER.class)
                .setSkipHeaderRecord(true)
                .get();

        CSV_WRITE_FORMAT = CSVFormat.DEFAULT.builder()
                .setHeader(CSV_HEADER.class)
                .get();

        CSV_DELIMITER = CSV_READ_FORMAT.getDelimiterString();
    }

    private final String path;
    private final Map<Long, BankAccount> bankAccountsMap;

    public CSVBankAccountRepository(String path) {
        this.path = path;
        bankAccountsMap = readSourceFile();
    }

    private Map<Long, BankAccount> readSourceFile() {
        File sourceFile = getSourceFile();

        try (CSVParser parser = CSVParser.parse(sourceFile, FILE_CHARSET, CSV_READ_FORMAT)) {
            List<CSVRecord> list = parser.getRecords();
            Map<Long, BankAccount> map = new HashMap<>(list.size());

            for (CSVRecord rec : list) {
                BankAccount account = convertCsvToBankAccount(rec);
                map.put(account.getId(), account);
            }

            return map;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private File getSourceFile() {
        File sourceFile = new File(path);

        if (!sourceFile.exists()) {
            try {
                sourceFile.createNewFile();
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }

        return sourceFile;
    }

    private BankAccount convertCsvToBankAccount(CSVRecord rec) {
        long ID = Long.parseLong(rec.get(CSV_HEADER.ID));
        BigDecimal BALANCE = new BigDecimal(rec.get(CSV_HEADER.BALANCE));

        return new BankAccount(ID, BALANCE);
    }

    @Override
    public BankAccount createBankAccount() {
        BankAccount newBankAccount = new BankAccount(generateNextId());

        bankAccountsMap.put(newBankAccount.getId(), newBankAccount);
        if (!writeToSourceFile()) {
            throw new RuntimeException("Failed to save bank account!");
        }

        return new BankAccount(newBankAccount);
    }

    private long generateNextId() {
        if (bankAccountsMap.isEmpty()) {
            return 1;
        }

        long maxId = Collections.max(bankAccountsMap.keySet());
        return maxId + 1;
    }

    @Override
    public Optional<BankAccount> findBankAccountById(long id) {
        if (bankAccountsMap.containsKey(id)) {
            return Optional.of(new BankAccount(bankAccountsMap.get(id)));
        }

        return Optional.empty();
    }

    @Override
    public boolean updateBankAccount(BankAccount newAccount) {
        if (!bankAccountsMap.containsKey(newAccount.getId())) {
            throw new IllegalArgumentException("Couldn't find account: " + newAccount.getId());
        }

        bankAccountsMap.put(newAccount.getId(), newAccount);

        return writeToSourceFile();
    }

    //TODO: consider creating map backup in case of writing fail
    private boolean writeToSourceFile() {
        try (
                BufferedWriter writer = Files.newBufferedWriter(
                        Paths.get(path),
                        FILE_CHARSET,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING
                );
                CSVPrinter printer = new CSVPrinter(writer, CSV_WRITE_FORMAT)
        ) {
            for (BankAccount account : bankAccountsMap.values()) {
                printer.printRecord(
                        account.getId(),
                        account.getBalance().toPlainString()
                );
            }

            printer.flush();
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }

        return true;
    }
}
