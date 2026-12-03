package controller;

import dao.AccountDAO;
import dao.TransactionDAO;
import model.*;
import java.util.List;

public class AccountController {

    private final AccountDAO accountDAO;
    private final TransactionDAO transactionDAO;

    public AccountController() {
        this.accountDAO = new AccountDAO();
        this.transactionDAO = new TransactionDAO();
    }

    public List<Account> getAccountsForCustomer(String customerId) {
        return accountDAO.findByCustomerId(customerId);
    }

    public Account findAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            return null;
        }
        return accountDAO.findByAccountNumber(accountNumber.trim());
    }

    public List<Transaction> getTransactionsForAccount(String accountNumber) {
        if (accountNumber == null || accountNumber.isBlank()) {
            return List.of();
        }
        return transactionDAO.findByAccountNumber(accountNumber.trim());
    }

    public String createAccount(
            Customer owner,
            String accountType,
            String accountNumber,
            double initialAmount,
            String branch,
            String companyName,
            String companyAddress) {

        if (owner == null) {
            return "No active customer selected.";
        }
        if (accountNumber == null || accountNumber.isBlank()) {
            return "Account number is required.";
        }
        if (initialAmount < 0) {
            return "Initial amount cannot be negative.";
        }

        String accNum = accountNumber.trim();
        if (accountDAO.findByAccountNumber(accNum) != null) {
            return "Account number '" + accNum + "' already exists.";
        }

        String chosenBranch = (branch == null || branch.isBlank()) ? "Main" : branch.trim();
        String normalizedType = accountType == null ? "" : accountType.trim().toUpperCase();

        Account newAccount;
        switch (normalizedType) {
            case "SAVINGS" -> newAccount = new SavingsAccount(accNum, initialAmount, chosenBranch, owner);
            case "INVESTMENT" -> {
                if (initialAmount < InvestmentAccount.MINIMUM_OPENING_DEPOSIT) {
                    return String.format("Investment account requires at least %.2f.",
                            InvestmentAccount.MINIMUM_OPENING_DEPOSIT);
                }
                newAccount = new InvestmentAccount(accNum, initialAmount, chosenBranch, owner);
            }
            case "CHEQUE" -> {
                if (companyName == null || companyName.isBlank()
                        || companyAddress == null || companyAddress.isBlank()) {
                    return "Cheque account requires Company Name and Company Address.";
                }
                newAccount = new ChequeAccount(
                        accNum,
                        initialAmount,
                        chosenBranch,
                        owner,
                        companyName.trim(),
                        companyAddress.trim()
                );
            }
            default -> {
                return "Unsupported account type: " + accountType;
            }
        }

        if (!accountDAO.saveAccount(newAccount)) {
            return "Failed to save account to database.";
        }

        if (initialAmount > 0) {
            String txId = "TX-" + System.currentTimeMillis();
            transactionDAO.recordTransaction(new Transaction(txId, accNum, "OPENING_DEPOSIT", initialAmount));
        }
        return "OK";
    }

    public String deposit(String accountNumber, double amount) {
        if (amount <= 0) {
            return "Deposit amount must be greater than 0.";
        }
        Account account = findAccount(accountNumber);
        if (account == null) {
            return "Account not found.";
        }

        boolean ok = account.deposit(amount);
        if (!ok) {
            return "Deposit rejected by account rules.";
        }

        if (!accountDAO.updateBalance(account.getAccountNumber(), account.getBalance())) {
            return "Failed to update balance in database.";
        }

        String txId = "TX-" + System.currentTimeMillis();
        transactionDAO.recordTransaction(new Transaction(txId, account.getAccountNumber(), "DEPOSIT", amount));
        return "OK";
    }

    public String withdraw(String accountNumber, double amount) {
        if (amount <= 0) {
            return "Withdrawal amount must be greater than 0.";
        }
        Account account = findAccount(accountNumber);
        if (account == null) {
            return "Account not found.";
        }

        boolean ok = account.withdraw(amount);
        if (!ok) {
            return "Withdrawal denied (insufficient funds or account withdrawal restriction).";
        }

        if (!accountDAO.updateBalance(account.getAccountNumber(), account.getBalance())) {
            return "Failed to update balance in database.";
        }

        String txId = "TX-" + System.currentTimeMillis();
        transactionDAO.recordTransaction(new Transaction(txId, account.getAccountNumber(), "WITHDRAWAL", amount));
        return "OK";
    }

    public String applyMonthlyInterest(String accountNumber) {
        Account account = findAccount(accountNumber);
        if (account == null) {
            return "Account not found.";
        }
        if (!(account instanceof InterestBearing interestAccount)) {
            return "This account type does not earn interest.";
        }

        double before = account.getBalance();
        interestAccount.applyInterest();
        double interestEarned = account.getBalance() - before;

        if (!accountDAO.updateBalance(account.getAccountNumber(), account.getBalance())) {
            return "Failed to save updated interest balance.";
        }

        if (interestEarned > 0) {
            String txId = "TX-" + System.currentTimeMillis();
            transactionDAO.recordTransaction(new Transaction(txId, account.getAccountNumber(), "INTEREST", interestEarned));
        }
        return String.format("OK: Applied interest of %.2f.", interestEarned);
    }
}