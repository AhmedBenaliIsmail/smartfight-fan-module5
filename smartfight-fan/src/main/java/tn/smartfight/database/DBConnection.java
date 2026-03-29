package tn.smartfight.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Singleton JDBC connection to the smartfight MySQL database.
 * Adjust URL / credentials to match your local environment.
 */
public class DBConnection {

    private static final String URL      = "jdbc:mysql://localhost:3306/smartfight?useSSL=false&serverTimezone=UTC&characterEncoding=UTF-8";
    private static final String USER     = "root";
    private static final String PASSWORD = "";   // ← change if needed

    private static Connection instance;

    private DBConnection() {}

    public static Connection getInstance() {
        try {
            if (instance == null || instance.isClosed()) {
                instance = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("[DB] Connection established.");
            }
        } catch (SQLException e) {
            System.err.println("[DB] Connection failed: " + e.getMessage());
            throw new RuntimeException("Cannot connect to database", e);
        }
        return instance;
    }
}
