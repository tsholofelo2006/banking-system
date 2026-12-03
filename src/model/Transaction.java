package model;

import java.time.LocalDateTime;

public class Transaction {
    private final String transactionId;
    private final String accountNumber;
    private final String type;
    private final double amount;
    private final LocalDateTime timestamp;

    public Transaction(String transactionId, String accountNumber, String type, double amount) {
        this(transactionId, accountNumber, type, amount, LocalDateTime.now());
    }

    public Transaction(
            String transactionId,
            String accountNumber,
            String type,
            double amount,
            LocalDateTime timestamp) {
        if (transactionId == null || transactionId.isBlank()) {
            throw new IllegalArgumentException("Transaction ID is required.");
        }
        if (accountNumber == null || accountNumber.isBlank()) {
            throw new IllegalArgumentException("Account number is required.");
        }
        if (type == null || type.isBlank()) {
            throw new IllegalArgumentException("Transaction type is required.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Transaction amount must be positive.");
        }
        this.transactionId = transactionId.trim();
        this.accountNumber = accountNumber.trim();
        this.type = type.trim();
        this.amount = amount;
        this.timestamp = timestamp != null ? timestamp : LocalDateTime.now();
    }

    public String getTransactionId() {
        return transactionId;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}