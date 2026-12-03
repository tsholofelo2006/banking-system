package model;

public class SavingsAccount extends Account implements InterestBearing {
    public static final double MONTHLY_INTEREST_RATE = 0.0005; // 0.05%

    public SavingsAccount(String accountNumber, double initialBalance, String branch, Customer owner) {
        super(accountNumber, initialBalance, branch, owner);
    }

    @Override
    public boolean withdraw(double amount) {
        // Savings accounts do not allow withdrawals
        return false;
    }

    @Override
    public double calculateMonthlyInterest() {
        return getBalance() * MONTHLY_INTEREST_RATE;
    }

    @Override
    public void applyInterest() {
        double interest = calculateMonthlyInterest();
        if (interest > 0) {
            setBalance(getBalance() + interest);
        }
    }
}