package storage;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import model.Account;
import model.AccountType;
import model.CheckingAccount;
import model.SavingsAccount;
import model.Transaction;
import model.TransactionType;
import model.User;
import utils.PasswordUtil;

public class DataStore {
    private final Path dataDirectory;

    public DataStore(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
    }

    public BankDatabase load() {
        try {
            Files.createDirectories(dataDirectory);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not create data directory.", ex);
        }

        BankDatabase database = new BankDatabase();
        loadUsers(database);
        loadAccounts(database);
        loadTransactions(database);
        seedAdmin(database);
        save(database);
        return database;
    }

    public void save(BankDatabase database) {
        write("users.json", usersToJson(database));
        write("accounts.json", accountsToJson(database));
        write("transactions.json", transactionsToJson(database));
    }

    private void seedAdmin(BankDatabase database) {
        if (database.findUserByUsername("admin") == null) {
            database.addUser(new User("user-admin", "BankVault Admin", "admin", PasswordUtil.hash("Admin123"), true));
        }
    }

    private void loadUsers(BankDatabase database) {
        for (Object item : readArray("users.json")) {
            Map<String, Object> userMap = castMap(item);
            List<String> accountIds = new ArrayList<>();
            for (Object accountId : castList(userMap.get("accountIds"))) {
                accountIds.add((String) accountId);
            }
            database.addUser(new User(
                    (String) userMap.get("id"),
                    (String) userMap.get("name"),
                    (String) userMap.get("username"),
                    (String) userMap.get("passwordHash"),
                    Boolean.TRUE.equals(userMap.get("admin")),
                    accountIds));
        }
    }

    private void loadAccounts(BankDatabase database) {
        for (Object item : readArray("accounts.json")) {
            Map<String, Object> accountMap = castMap(item);
            AccountType type = AccountType.valueOf((String) accountMap.get("type"));
            String id = (String) accountMap.get("id");
            String ownerId = (String) accountMap.get("ownerId");
            double balance = number(accountMap.get("balance"));
            Account account = type == AccountType.SAVINGS
                    ? new SavingsAccount(id, ownerId, balance)
                    : new CheckingAccount(id, ownerId, balance);
            database.addAccount(account);
        }
    }

    private void loadTransactions(BankDatabase database) {
        for (Object item : readArray("transactions.json")) {
            Map<String, Object> transactionMap = castMap(item);
            database.addTransaction(new Transaction(
                    (String) transactionMap.get("id"),
                    (String) transactionMap.get("accountId"),
                    (String) transactionMap.get("relatedAccountId"),
                    TransactionType.valueOf((String) transactionMap.get("type")),
                    number(transactionMap.get("amount")),
                    LocalDateTime.parse((String) transactionMap.get("timestamp")),
                    (String) transactionMap.get("description")));
        }
    }

    private List<Map<String, Object>> usersToJson(BankDatabase database) {
        List<Map<String, Object>> users = new ArrayList<>();
        for (User user : database.getUsers()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("id", user.getId());
            entry.put("name", user.getName());
            entry.put("username", user.getUsername());
            entry.put("passwordHash", user.getPasswordHash());
            entry.put("admin", user.isAdmin());
            entry.put("accountIds", new ArrayList<>(user.getAccountIds()));
            users.add(entry);
        }
        return users;
    }

    private List<Map<String, Object>> accountsToJson(BankDatabase database) {
        List<Map<String, Object>> accounts = new ArrayList<>();
        for (Account account : database.getAccounts()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("id", account.getId());
            entry.put("ownerId", account.getOwnerId());
            entry.put("type", account.getType().name());
            entry.put("balance", account.getBalance());
            accounts.add(entry);
        }
        return accounts;
    }

    private List<Map<String, Object>> transactionsToJson(BankDatabase database) {
        List<Map<String, Object>> transactions = new ArrayList<>();
        for (Transaction transaction : database.getTransactions()) {
            Map<String, Object> entry = new LinkedHashMap<>();
            entry.put("id", transaction.getId());
            entry.put("accountId", transaction.getAccountId());
            entry.put("relatedAccountId", transaction.getRelatedAccountId());
            entry.put("type", transaction.getType().name());
            entry.put("amount", transaction.getAmount());
            entry.put("timestamp", transaction.getTimestamp().toString());
            entry.put("description", transaction.getDescription());
            transactions.add(entry);
        }
        return transactions;
    }

    private List<Object> readArray(String fileName) {
        Path path = dataDirectory.resolve(fileName);
        if (!Files.exists(path)) {
            write(fileName, new ArrayList<>());
        }
        try {
            Object parsed = SimpleJson.parse(Files.readString(path, StandardCharsets.UTF_8));
            return castList(parsed);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not read " + fileName + ".", ex);
        }
    }

    private void write(String fileName, Object value) {
        try {
            Files.writeString(dataDirectory.resolve(fileName), SimpleJson.stringify(value), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new IllegalStateException("Could not write " + fileName + ".", ex);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> castMap(Object value) {
        return (Map<String, Object>) value;
    }

    @SuppressWarnings("unchecked")
    private List<Object> castList(Object value) {
        if (value == null) {
            return new ArrayList<>();
        }
        return (List<Object>) value;
    }

    private double number(Object value) {
        return ((Number) value).doubleValue();
    }
}
