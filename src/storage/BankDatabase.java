package storage;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import model.Account;
import model.Transaction;
import model.User;

public class BankDatabase {
    private final Map<String, User> usersById = new HashMap<>();
    private final Map<String, User> usersByUsername = new HashMap<>();
    private final Map<String, Account> accountsById = new HashMap<>();
    private final List<Transaction> transactions = new ArrayList<>();

    public Collection<User> getUsers() {
        return usersById.values();
    }

    public User findUserById(String id) {
        return usersById.get(id);
    }

    public User findUserByUsername(String username) {
        return usersByUsername.get(username.toLowerCase());
    }

    public void addUser(User user) {
        usersById.put(user.getId(), user);
        usersByUsername.put(user.getUsername().toLowerCase(), user);
    }

    public void removeUser(String userId) {
        User user = usersById.remove(userId);
        if (user != null) {
            usersByUsername.remove(user.getUsername().toLowerCase());
            for (String accountId : user.getAccountIds()) {
                accountsById.remove(accountId);
            }
            transactions.removeIf(transaction -> user.getAccountIds().contains(transaction.getAccountId()));
        }
    }

    public Collection<Account> getAccounts() {
        return accountsById.values();
    }

    public Account findAccountById(String id) {
        return accountsById.get(id);
    }

    public void addAccount(Account account) {
        accountsById.put(account.getId(), account);
    }

    public List<Transaction> getTransactions() {
        return transactions;
    }

    public void addTransaction(Transaction transaction) {
        transactions.add(transaction);
    }
}
