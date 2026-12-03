package dao;

import model.Transaction;
import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public boolean recordTransaction(Transaction tx) {
        String sql = """
            INSERT INTO transactions (account_number, transaction_type, amount, transaction_date)
            VALUES (?, ?, ?, ?)
            """;

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, tx.getAccountNumber());
            pstmt.setString(2, tx.getTransactionType());
            pstmt.setBigDecimal(3, tx.getAmount());
            pstmt.setString(4, tx.getTransactionDate().format(FORMATTER));

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error recording transaction: " + e.getMessage());
            return false;
        }
    }

    public List<Transaction> findByAccountNumber(String accountNumber) {
        List<Transaction> list = new ArrayList<>();
        String sql = "SELECT * FROM transactions WHERE account_number = ? ORDER BY transaction_id DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    int id = rs.getInt("transaction_id");
                    String accNum = rs.getString("account_number");
                    String type = rs.getString("transaction_type");
                    BigDecimal amount = BigDecimal.valueOf(rs.getDouble("amount"));
                    String dateStr = rs.getString("transaction_date");

                    LocalDateTime dateTime;
                    try {
                        dateTime = LocalDateTime.parse(dateStr, FORMATTER);
                    } catch (Exception ex) {
                        dateTime = LocalDateTime.now();
                    }

                    list.add(new Transaction(id, accNum, type, amount, dateTime));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching transactions: " + e.getMessage());
        }
        return list;
    }
}