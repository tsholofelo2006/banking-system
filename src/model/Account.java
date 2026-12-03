package model;

public abstract class Account {
    private final String accountNumber;
    private double balance;
    private String branch;
    private final Customer owner;

    protected Account(String accountNumber, double initialBalance, String branch, Customer owner) {
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number is required.");
        }
        if (branch == null || branch.isBlank()) {
            throw new IllegalArgumentException("Branch is required.");
        }
        if (owner == null) {
            throw new IllegalArgumentException("An account cannot exist without a customer.");
        }
        if (initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }

        this.accountNumber = accountNumber.trim();
        this.balance = initialBalance;
        this.branch = branch.trim();
        this.owner = owner;
        owner.addAccount(this);
    }

    public boolean deposit(double amount) {
        if (amount <= 0) {
            return false;
        }
        this.balance += amount;
        return true;
    }

    // Overloaded deposit example (e.g., recording a reference note alongside deposit)
    public boolean deposit(double amount, String referenceNote) {
        return deposit(amount);
    }

    public abstract boolean withdraw(double amount);

    public String getAccountNumber() {
        return accountNumber;
    }

    public double getBalance() {
        return balance;
    }

    public String getBranch() {
        return branch;
    }

    public Customer getOwner() {
        return owner;
    }

    protected void setBalance(double balance) {
        if (balance < 0) {
            throw new IllegalArgumentException("Balance cannot be negative.");
        }
        this.balance = balance;
    }

    public void setBranch(String branch) {
        if (branch == null || branch.isBlank()) {
            throw new IllegalArgumentException("Branch cannot be blank.");
        }
        this.branch = branch.trim();
    }
}