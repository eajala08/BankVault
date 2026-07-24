package model;

public class CheckingAccount extends Account {
    public CheckingAccount(String id, String ownerId, double balance) {
        super(id, ownerId, AccountType.CHECKING, balance);
    }

    @Override
    public double calculateMonthlyInterest() {
        return 0.0;
    }

    @Override
    public double projectBalance(int months) {
        return getBalance();
    }
}
