package model;

public class InvestmentAccount extends Account implements InterestBearing {
    public static final double MINIMUM_OPENING_DEPOSIT = 500.00; // BWP 500.00
    public static final double MONTHLY_INTEREST_RATE = 0.05; // 5%

    public InvestmentAccount(String accountNumber, double initialDeposit, String branch, Customer owner) {
        super(accountNumber, initialDeposit, branch, owner);
        if (initialDeposit < MINIMUM_OPENING_DEPOSIT) {
            throw new IllegalArgumentException(
                "Investment account can only be opened with an initial deposit of BWP 500.00 or more."
            );
        }
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0 || amount > getBalance()) {
            return false;
        }
        setBalance(getBalance() - amount);
        return true;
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