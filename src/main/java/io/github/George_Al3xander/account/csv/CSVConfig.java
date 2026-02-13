package io.github.George_Al3xander.account.csv;

import org.apache.commons.csv.CSVFormat;

import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;

public final class CSVConfig {
    private CSVConfig() {
    }

    public static final CSVFormat READ_FORMAT;
    public static final CSVFormat WRITE_FORMAT;
    public static final String DELIMITER;

    public static final Charset FILE_CHARSET;

    public enum CSV_HEADER {
        ID,
        BALANCE
    }

    static {
        FILE_CHARSET = StandardCharsets.UTF_8;

        READ_FORMAT = CSVFormat.DEFAULT.builder()
                .setHeader(CSV_HEADER.class)
                .setSkipHeaderRecord(true)
                .get();

        WRITE_FORMAT = CSVFormat.DEFAULT.builder()
                .setHeader(CSV_HEADER.class)
                .get();

        DELIMITER = READ_FORMAT.getDelimiterString();
    }
}
