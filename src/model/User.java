package model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class User {
    private final String id;
    private final String name;
    private final String username;
    private final String passwordHash;
    private final boolean admin;
    private final List<String> accountIds;

    public User(String id, String name, String username, String passwordHash, boolean admin) {
        this(id, name, username, passwordHash, admin, new ArrayList<>());
    }

    public User(String id, String name, String username, String passwordHash, boolean admin, List<String> accountIds) {
        this.id = id;
        this.name = name;
        this.username = username;
        this.passwordHash = passwordHash;
        this.admin = admin;
        this.accountIds = new ArrayList<>(accountIds);
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getUsername() {
        return username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isAdmin() {
        return admin;
    }

    public List<String> getAccountIds() {
        return Collections.unmodifiableList(accountIds);
    }

    public void addAccountId(String accountId) {
        if (!accountIds.contains(accountId)) {
            accountIds.add(accountId);
        }
    }
}
