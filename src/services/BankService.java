package services;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import exceptions.NotFoundException;
import model.Account;
import model.AccountType;
import model.CheckingAccount;
import model.SavingsAccount;
import model.Transaction;
import model.TransactionType;
import model.User;
import storage.BankDatabase;
import storage.DataStore;
import utils.IdGenerator;
import utils.MoneyUtil;

public class BankService {
    private final BankDatabase database;
    private final DataStore dataStore;

    public BankService(BankDatabase database, DataStore dataStore) {
        this.database = database;
        this.dataStore = dataStore;
    }

    public Account createAccount(User owner, AccountType type) {
        Account account = type == AccountType.SAVINGS
                ? new SavingsAccount(IdGenerator.create("acct"), owner.getId(), 0)
                : new CheckingAccount(IdGenerator.create("acct"), owner.getId(), 0);
        owner.addAccountId(account.getId());
        database.addAccount(account);
        dataStore.save(database);
        return account;
    }

    public void deposit(User user, String accountId, double amount) {
        Account account = requireOwnedAccount(user, accountId);
        account.deposit(MoneyUtil.roundCents(amount));
        record(account.getId(), null, TransactionType.DEPOSIT, amount, "Deposit");
        dataStore.save(database);
    }

    public void withdraw(User user, String accountId, double amount) {
        Account account = requireOwnedAccount(user, accountId);
        account.withdraw(MoneyUtil.roundCents(amount));
        record(account.getId(), null, TransactionType.WITHDRAWAL, amount, "Withdrawal");
        dataStore.save(database);
    }

    public void transfer(User fromUser, String fromAccountId, String toUsername, double amount) {
        Account fromAccount = requireOwnedAccount(fromUser, fromAccountId);
        User toUser = database.findUserByUsername(toUsername);
        if (toUser == null || toUser.getAccountIds().isEmpty()) {
            throw new NotFoundException("Recipient must exist and have at least one account.");
        }
        Account toAccount = requireAccount(toUser.getAccountIds().get(0));
        double rounded = MoneyUtil.roundCents(amount);
        fromAccount.withdraw(rounded);
        toAccount.deposit(rounded);
        record(fromAccount.getId(), toAccount.getId(), TransactionType.TRANSFER_OUT, rounded,
                "Transfer to " + toUser.getUsername());
        record(toAccount.getId(), fromAccount.getId(), TransactionType.TRANSFER_IN, rounded,
                "Transfer from " + fromUser.getUsername());
        dataStore.save(database);
    }

    public void applyMonthlyInterest(User user, String accountId) {
        Account account = requireOwnedAccount(user, accountId);
        double interest = MoneyUtil.roundCents(account.calculateMonthlyInterest());
        if (interest <= 0) {
            throw new IllegalArgumentException("Only savings accounts earn interest.");
        }
        account.deposit(interest);
        record(account.getId(), null, TransactionType.INTEREST, interest, "Monthly savings interest");
        dataStore.save(database);
    }

    public List<Account> getAccounts(User user) {
        List<Account> accounts = new ArrayList<>();
        for (String accountId : user.getAccountIds()) {
            Account account = database.findAccountById(accountId);
            if (account != null) {
                accounts.add(account);
            }
        }
        accounts.sort(Comparator.comparing(Account::getType).thenComparing(Account::getId));
        return accounts;
    }

    public List<Transaction> getTransactions(User user) {
        List<Transaction> transactions = new ArrayList<>();
        for (Transaction transaction : database.getTransactions()) {
            if (user.getAccountIds().contains(transaction.getAccountId())) {
                transactions.add(transaction);
            }
        }
        transactions.sort(Comparator.comparing(Transaction::getTimestamp).reversed());
        return transactions;
    }

    public List<Transaction> searchTransactions(User user, String keyword) {
        String needle = keyword.toLowerCase(Locale.US);
        List<Transaction> matches = new ArrayList<>();
        for (Transaction transaction : getTransactions(user)) {
            if (transaction.getDescription().toLowerCase(Locale.US).contains(needle)
                    || transaction.getType().name().toLowerCase(Locale.US).contains(needle)
                    || transaction.getAccountId().toLowerCase(Locale.US).contains(needle)) {
                matches.add(transaction);
            }
        }
        return matches;
    }

    public Path exportStatement(User user, Path exportDirectory) {
        try {
            Files.createDirectories(exportDirectory);
            Path path = exportDirectory.resolve(user.getUsername() + "-statement.txt");
            List<String> lines = new ArrayList<>();
            lines.add("BankVault Statement for " + user.getName());
            lines.add("Generated: " + LocalDateTime.now());
            lines.add("");
            for (Account account : getAccounts(user)) {
                lines.add(account.getType() + " " + account.getId() + " balance: " + MoneyUtil.format(account.getBalance()));
            }
            lines.add("");
            lines.add("Transactions");
            for (Transaction transaction : getTransactions(user)) {
                lines.add(formatTransaction(transaction));
            }
            Files.write(path, lines, StandardCharsets.UTF_8);
            return path;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not export statement.", ex);
        }
    }

    public String formatTransaction(Transaction transaction) {
        return transaction.getTimestamp() + " | " + transaction.getType() + " | "
                + MoneyUtil.format(transaction.getAmount()) + " | " + transaction.getDescription()
                + " | account " + transaction.getAccountId();
    }

    public Account requireOwnedAccount(User user, String accountId) {
        if (!user.getAccountIds().contains(accountId)) {
            throw new NotFoundException("Account not found for this user.");
        }
        return requireAccount(accountId);
    }

    private Account requireAccount(String accountId) {
        Account account = database.findAccountById(accountId);
        if (account == null) {
            throw new NotFoundException("Account not found.");
        }
        return account;
    }

    private void record(String accountId, String relatedAccountId, TransactionType type, double amount, String description) {
        database.addTransaction(new Transaction(IdGenerator.create("txn"), accountId, relatedAccountId, type,
                MoneyUtil.roundCents(amount), LocalDateTime.now(), description));
    }
}
