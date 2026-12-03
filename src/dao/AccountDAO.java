package dao;

import model.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AccountDAO {

    private final CustomerDAO customerDAO = new CustomerDAO();

    public boolean saveAccount(Account account) {
        String sql = """
            INSERT INTO accounts (account_number, customer_id, account_type, balance, company_name, company_address)
            VALUES (?, ?, ?, ?, ?, ?)
            """;

        String customerId = account.getOwner() != null ? account.getOwner().getCustomerId() : "";
        String accountType = switch (account) {
            case SavingsAccount ignored -> "SAVINGS";
            case InvestmentAccount ignored -> "INVESTMENT";
            case ChequeAccount ignored -> "CHEQUE";
            default -> account.getClass().getSimpleName().toUpperCase();
        };

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, account.getAccountNumber());
            pstmt.setString(2, customerId);
            pstmt.setString(3, accountType);
            pstmt.setDouble(4, account.getBalance());

            if (account instanceof ChequeAccount cheque) {
                pstmt.setString(5, cheque.getCompanyName());
                pstmt.setString(6, cheque.getCompanyAddress());
            } else {
                pstmt.setNull(5, Types.VARCHAR);
                pstmt.setNull(6, Types.VARCHAR);
            }

            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error saving account: " + e.getMessage());
            return false;
        }
    }

    public Account findByAccountNumber(String accountNumber) {
        String sql = "SELECT * FROM accounts WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, accountNumber);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error finding account: " + e.getMessage());
        }
        return null;
    }

    public List<Account> findByCustomerId(String customerId) {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts WHERE customer_id = ? ORDER BY account_number";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, customerId);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("Error loading accounts for customer: " + e.getMessage());
        }
        return accounts;
    }

    public List<Account> findAll() {
        List<Account> accounts = new ArrayList<>();
        String sql = "SELECT * FROM accounts ORDER BY account_number";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                accounts.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error listing accounts: " + e.getMessage());
        }
        return accounts;
    }

    public boolean updateBalance(String accountNumber, double newBalance) {
        String sql = "UPDATE accounts SET balance = ? WHERE account_number = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDouble(1, newBalance);
            pstmt.setString(2, accountNumber);
            return pstmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating balance: " + e.getMessage());
            return false;
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        String accNum = rs.getString("account_number");
        String custId = rs.getString("customer_id");
        String type = rs.getString("account_type");
        double balance = rs.getDouble("balance");
        Customer owner = customerDAO.findById(custId);
        String branch = "Main";

        return switch (type.toUpperCase()) {
            case "SAVINGS" -> new SavingsAccount(accNum, balance, branch, owner);
            case "INVESTMENT" -> new InvestmentAccount(accNum, balance, branch, owner);
            case "CHEQUE" -> new ChequeAccount(
                accNum,
                balance,
                branch,
                owner,
                rs.getString("company_name"),
                rs.getString("company_address")
            );
            default -> throw new SQLException("Unknown account type: " + type);
        };
    }
}