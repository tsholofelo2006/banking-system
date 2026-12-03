package dao;

import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String DB_URL = "jdbc:sqlite:db/banking.db";
    private static final String SCHEMA_PATH = "db/schema.sql";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(DB_URL);
        try (Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON;");
        }
        return conn;
    }

    public static void initializeDatabase() {
        try {
            Files.createDirectories(Path.of("db"));
            String sql = Files.readString(Path.of(SCHEMA_PATH));
            String[] statements = sql.split(";");

            try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
                for (String rawStatement : statements) {
                    String trimmed = rawStatement.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize database: " + e.getMessage(), e);
        }
    }
}