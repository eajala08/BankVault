package services;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import exceptions.AuthenticationException;
import exceptions.NotFoundException;
import model.Account;
import model.User;
import storage.BankDatabase;
import storage.DataStore;

public class AdminService {
    private final BankDatabase database;
    private final DataStore dataStore;

    public AdminService(BankDatabase database, DataStore dataStore) {
        this.database = database;
        this.dataStore = dataStore;
    }

    public List<User> getAllCustomers(User admin) {
        requireAdmin(admin);
        List<User> customers = new ArrayList<>(database.getUsers());
        customers.sort(Comparator.comparing(User::getUsername));
        return customers;
    }

    public List<User> searchCustomers(User admin, String keyword) {
        requireAdmin(admin);
        String needle = keyword.toLowerCase(Locale.US);
        List<User> matches = new ArrayList<>();
        for (User user : database.getUsers()) {
            if (user.getName().toLowerCase(Locale.US).contains(needle)
                    || user.getUsername().toLowerCase(Locale.US).contains(needle)
                    || user.getId().toLowerCase(Locale.US).contains(needle)) {
                matches.add(user);
            }
        }
        return matches;
    }

    public void deleteCustomer(User admin, String username) {
        requireAdmin(admin);
        User user = database.findUserByUsername(username);
        if (user == null) {
            throw new NotFoundException("Customer not found.");
        }
        if (user.isAdmin()) {
            throw new AuthenticationException("Admin accounts cannot be deleted from the terminal.");
        }
        database.removeUser(user.getId());
        dataStore.save(database);
    }

    public double getTotalBankAssets(User admin) {
        requireAdmin(admin);
        double total = 0;
        for (Account account : database.getAccounts()) {
            total += account.getBalance();
        }
        return total;
    }

    public int getTotalCustomers(User admin) {
        requireAdmin(admin);
        return database.getUsers().size();
    }

    private void requireAdmin(User user) {
        if (user == null || !user.isAdmin()) {
            throw new AuthenticationException("Admin access required.");
        }
    }
}
