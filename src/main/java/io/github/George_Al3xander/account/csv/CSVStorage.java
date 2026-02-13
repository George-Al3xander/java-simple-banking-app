package io.github.George_Al3xander.account.csv;

import io.github.George_Al3xander.account.BankAccount;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVPrinter;
import org.apache.commons.csv.CSVRecord;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.List;

public final class CSVStorage {
    private CSVStorage() {
    }

    public static List<BankAccount> load(String path) throws IOException {
        File sourceFile = new File(path);
        sourceFile.createNewFile();

        try (CSVParser parser = CSVParser.parse(sourceFile, CSVConfig.FILE_CHARSET, CSVConfig.READ_FORMAT)) {
            List<CSVRecord> recordsList = parser.getRecords();
            List<BankAccount> bankAccountList = new ArrayList<>(recordsList.size());

            for (CSVRecord rec : recordsList) {
                bankAccountList.add(mapToBankAccount(rec));
            }

            return bankAccountList;
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    public static void save(String path, List<BankAccount> bankAccounts) throws IOException {
        try (
                BufferedWriter writer = Files.newBufferedWriter(
                        Paths.get(path),
                        CSVConfig.FILE_CHARSET,
                        StandardOpenOption.CREATE,
                        StandardOpenOption.TRUNCATE_EXISTING
                );
                CSVPrinter printer = new CSVPrinter(writer, CSVConfig.WRITE_FORMAT)
        ) {
            for (BankAccount account : bankAccounts) {

                printer.printRecord(
                        account.getId(),
                        account.getBalance().toPlainString()
                );
            }

            printer.flush();
        } catch (IOException e) {
            throw new IOException(e);
        }
    }

    private static BankAccount mapToBankAccount(CSVRecord record) {
        return new BankAccount(
                Long.parseLong(
                        record.get(CSVConfig.CSV_HEADER.ID)
                ),
                new BigDecimal(
                        record.get(CSVConfig.CSV_HEADER.BALANCE)
                )
        );
    }
}
