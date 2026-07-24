package services;

import exceptions.AuthenticationException;
import model.User;
import storage.BankDatabase;
import storage.DataStore;
import utils.IdGenerator;
import utils.PasswordUtil;

public class AuthService {
    private final BankDatabase database;
    private final DataStore dataStore;
    private User currentUser;

    public AuthService(BankDatabase database, DataStore dataStore) {
        this.database = database;
        this.dataStore = dataStore;
    }

    public User register(String name, String username, String password) {
        if (database.findUserByUsername(username) != null) {
            throw new AuthenticationException("That username is already taken.");
        }
        PasswordUtil.validatePassword(password);
        User user = new User(IdGenerator.create("user"), name, username, PasswordUtil.hash(password), false);
        database.addUser(user);
        dataStore.save(database);
        return user;
    }

    public User login(String username, String password) {
        User user = database.findUserByUsername(username);
        if (user == null || !user.getPasswordHash().equals(PasswordUtil.hash(password))) {
            throw new AuthenticationException("Invalid username or password.");
        }
        currentUser = user;
        return user;
    }

    public void logout() {
        currentUser = null;
    }

    public User getCurrentUser() {
        return currentUser;
    }
}
