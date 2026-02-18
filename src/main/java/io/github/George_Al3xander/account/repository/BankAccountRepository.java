package io.github.George_Al3xander.account.repository;

import io.github.George_Al3xander.account.BankAccount;
import io.github.George_Al3xander.account.csv.CSVStorage;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

public class BankAccountRepository implements IBankAccountRepository {
    private final String path;
    private Map<Long, BankAccount> bankAccountsMap;

    public BankAccountRepository(String path) {
        this.path = path;

        try {
            List<BankAccount> list = CSVStorage.load(path);
            bankAccountsMap = list.stream().collect(Collectors.toMap(BankAccount::getId, item -> item));
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public BankAccount createBankAccount() {
        BankAccount newBankAccount = new BankAccount(generateNextId());
        try {
            writeAccountToStorage(newBankAccount);
            return new BankAccount(newBankAccount);
        } catch (IOException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override
    public boolean updateBankAccount(BankAccount newAccount) {
        if (!bankAccountsMap.containsKey(newAccount.getId())) {
            throw new IllegalArgumentException("Couldn't find account: " + newAccount.getId());
        }
        try {
            writeAccountToStorage(newAccount);
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    private void writeAccountToStorage(BankAccount bankAccount) throws IOException {
        Map<Long, BankAccount> newMap = new HashMap<>(bankAccountsMap);
        newMap.put(bankAccount.getId(), new BankAccount(bankAccount));

        CSVStorage.save(path, newMap.values().stream().toList());
        bankAccountsMap = newMap;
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
}
