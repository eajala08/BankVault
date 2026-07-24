package model;

import exceptions.InsufficientFundsException;
import exceptions.InvalidAmountException;

public abstract class Account {
    private final String id;
    private final String ownerId;
    private final AccountType type;
    private double balance;

    protected Account(String id, String ownerId, AccountType type, double balance) {
        this.id = id;
        this.ownerId = ownerId;
        this.type = type;
        this.balance = balance;
    }

    public String getId() {
        return id;
    }

    public String getOwnerId() {
        return ownerId;
    }

    public AccountType getType() {
        return type;
    }

    public double getBalance() {
        return balance;
    }

    public void deposit(double amount) {
        validatePositive(amount);
        balance += amount;
    }

    public void withdraw(double amount) {
        validatePositive(amount);
        if (amount > balance) {
            throw new InsufficientFundsException("Insufficient funds for this withdrawal.");
        }
        balance -= amount;
    }

    protected void validatePositive(double amount) {
        if (amount <= 0) {
            throw new InvalidAmountException("Amount must be greater than zero.");
        }
    }

    public abstract double calculateMonthlyInterest();

    public abstract double projectBalance(int months);
}
