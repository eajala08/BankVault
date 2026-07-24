package model;

public class SavingsAccount extends Account {
    private static final double MONTHLY_INTEREST_RATE = 0.003;

    public SavingsAccount(String id, String ownerId, double balance) {
        super(id, ownerId, AccountType.SAVINGS, balance);
    }

    @Override
    public double calculateMonthlyInterest() {
        return getBalance() * MONTHLY_INTEREST_RATE;
    }

    @Override
    public double projectBalance(int months) {
        double projected = getBalance();
        for (int i = 0; i < months; i++) {
            projected += projected * MONTHLY_INTEREST_RATE;
        }
        return projected;
    }
}
