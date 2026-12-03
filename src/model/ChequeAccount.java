package model;

public class ChequeAccount extends Account {
    private String companyName;
    private String companyAddress;

    public ChequeAccount(
            String accountNumber,
            double initialBalance,
            String branch,
            Customer owner,
            String companyName,
            String companyAddress) {
        super(accountNumber, initialBalance, branch, owner);
        if (companyName == null || companyName.isBlank()) {
            throw new IllegalArgumentException("Cheque account requires employer company name.");
        }
        if (companyAddress == null || companyAddress.isBlank()) {
            throw new IllegalArgumentException("Cheque account requires employer company address.");
        }
        this.companyName = companyName.trim();
        this.companyAddress = companyAddress.trim();
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0 || amount > getBalance()) {
            return false;
        }
        setBalance(getBalance() - amount);
        return true;
    }

    public String getCompanyName() {
        return companyName;
    }

    public String getCompanyAddress() {
        return companyAddress;
    }

    public void setCompanyDetails(String companyName, String companyAddress) {
        if (companyName == null || companyName.isBlank() || companyAddress == null || companyAddress.isBlank()) {
            throw new IllegalArgumentException("Company name and address are required.");
        }
        this.companyName = companyName.trim();
        this.companyAddress = companyAddress.trim();
    }
}