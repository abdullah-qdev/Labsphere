package labsphere.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBConnection {

    // Default configuration for MySQL. 
    private static final String URL = "jdbc:mysql://localhost:3306/labsphere?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASSWORD = "password";
    
    // Add SQLite fallback for easy running if MySQL is unreachable
    private static final String SQLITE_URL = "jdbc:sqlite:labsphere.db";

    private DBConnection() {
        // Private constructor to prevent instantiation
    }

    public static Connection getConnection() throws SQLException {
        Connection conn = null;
        try {
            // Force load the MySQL JDBC driver
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("[DB] Database Connected Successfully to MySQL");
        } catch (ClassNotFoundException | SQLException e) {
            System.err.println("[DB] Failed to connect to MySQL: " + e.getMessage());
            System.out.println("[DB] Attempting SQLite fallback connection...");
            
            try {
                // If MySQL fails, fallback to a local SQLite database for demonstration/testing
                Class.forName("org.sqlite.JDBC");
                conn = DriverManager.getConnection(SQLITE_URL);
                System.out.println("[DB] Database Connected Successfully to SQLite Fallback");
                
                // create tables minimally if they don't exist
                setupSQLite(conn);
            } catch (ClassNotFoundException | SQLException ex) {
                System.err.println("[DB] Critical DB Error: Failed both MySQL and SQLite connectivity.");
                ex.printStackTrace();
                throw new SQLException("Cannot connect to any database.", ex);
            }
        }
        
        // Final sanity check
        if (conn == null) {
            throw new SQLException("Connection is somehow null!");
        }

        // Test with simple SELECT 1
        try (PreparedStatement stmt = conn.prepareStatement("SELECT 1");
             ResultSet rs = stmt.executeQuery()) {
             if (rs.next()) {
                 int val = rs.getInt(1);
                 if (val != 1) {
                     System.err.println("[DB] Validation failed: SELECT 1 returned " + val);
                 }
             }
        } catch (SQLException checkEx) {
            System.err.println("[DB] Connection Validation Failed: " + checkEx.getMessage());
            checkEx.printStackTrace();
            throw checkEx;
        }

        seedTestData(conn);
        return conn;
    }
    
    public static void seedTestData(Connection conn) {
        String sql = "INSERT IGNORE INTO tests (test_name, test_code, category, unit, min_range, max_range, image_url, description, price) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try {
            if (conn.getMetaData().getDatabaseProductName().toLowerCase().contains("sqlite")) {
                sql = "INSERT OR IGNORE INTO tests (test_name, test_code, category, unit, min_range, max_range, image_url, description, price) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            }
        } catch (SQLException e) {
            // fallback
        }
        
        String[][] data = {
            {"Kidney Function Test", "116", "General Pathology", "mg/dL", "0.6", "1.3", "https://images.unsplash.com/photo-1579165466541-74e2149021af?q=80&w=400&h=250&auto=format&fit=crop", "Monitors kidney health by measuring creatinine and other markers.", "45.0"},
            {"Complete Blood Count (CBC)", "101", "Hematology", "cells/μL", "4500", "11000", "https://images.unsplash.com/photo-1581093588401-fbb62a02f120?q=80&w=400&h=250&auto=format&fit=crop", "Standard blood test to check overall health and detect disorders like anemia.", "30.0"},
            {"Lipid Profile", "202", "Cardiology", "mg/dL", "0", "200", "https://images.unsplash.com/photo-1576086213369-97a306d36557?q=80&w=400&h=250&auto=format&fit=crop", "Measures cholesterol and fats in the blood to assess heart risk.", "55.0"},
            {"Chest X-Ray", "301", "Radiology", "N/A", "0", "0", "https://images.unsplash.com/photo-1516549655169-df83a0774514?q=80&w=400&h=250&auto=format&fit=crop", "Imaging test to view organs and structures inside the chest.", "75.0"},
            {"Urine Culture", "401", "Microbiology", "CFU/mL", "0", "10000", "https://images.unsplash.com/photo-1582719508461-905c673771fd?q=80&w=400&h=250&auto=format&fit=crop", "Detects bacteria or yeast in the urine that may cause a UTI.", "25.0"},
            {"Blood Glucose Fasting", "102", "Wellness", "mg/dL", "70", "100", "https://images.unsplash.com/photo-1505751172876-fa1923c5c528?q=80&w=400&h=250&auto=format&fit=crop", "Measures blood sugar level after an overnight fast to screen for diabetes.", "20.0"},
            {"Thyroid Function Test (TSH)", "501", "General Pathology", "mIU/L", "0.4", "4.0", "https://images.unsplash.com/photo-1579684385127-1ef15d508118?q=80&w=400&h=250&auto=format&fit=crop", "Checks how well the thyroid gland is working.", "40.0"},
            {"Echocardiogram", "203", "Cardiology", "%", "55", "70", "https://images.unsplash.com/photo-1473341304170-971dccb5ac1e?q=80&w=400&h=250&auto=format&fit=crop", "Ultrasound of the heart to see how it beats and pumps blood.", "120.0"},
            {"HbA1c", "103", "Wellness", "%", "4.0", "5.6", "https://images.unsplash.com/photo-1511174511562-5f7f18b854f8?q=80&w=400&h=250&auto=format&fit=crop", "Shows your average blood sugar levels over the past 2-3 months.", "35.0"},
            {"Liver Function Test (LFT)", "117", "General Pathology", "U/L", "7", "56", "https://images.unsplash.com/photo-1530026405186-ed1f139313f8?q=80&w=400&h=250&auto=format&fit=crop", "Measures proteins and liver enzymes to check liver health.", "50.0"}
        };
 
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            for (String[] row : data) {
                pstmt.setString(1, row[0]);
                pstmt.setString(2, row[1]);
                pstmt.setString(3, row[2]);
                pstmt.setString(4, row[3]);
                pstmt.setDouble(5, Double.parseDouble(row[4]));
                pstmt.setDouble(6, Double.parseDouble(row[5]));
                pstmt.setString(7, row[6]);
                pstmt.setString(8, row[7]);
                pstmt.setDouble(9, Double.parseDouble(row[8]));
                pstmt.executeUpdate();
            }
            System.out.println("[DB] Sample test data checked/seeded with high-quality imagery.");
            
            // Migration: Update existing placeholder images to high-quality ones
            String updateSql = "UPDATE tests SET image_url = ? WHERE test_code = ? AND image_url LIKE '%placehold.co%'";
            try (PreparedStatement upstmt = conn.prepareStatement(updateSql)) {
                for (String[] row : data) {
                    upstmt.setString(1, row[6]);
                    upstmt.setString(2, row[1]);
                    upstmt.executeUpdate();
                }
            }
        } catch (SQLException e) {
            System.err.println("[DB] Seed check failed: " + e.getMessage());
        }
    }
    
    private static void setupSQLite(Connection conn) {
        try {
            conn.createStatement().execute("CREATE TABLE IF NOT EXISTS patients (id INTEGER PRIMARY KEY AUTOINCREMENT, full_name TEXT NOT NULL, age INTEGER, gender TEXT, phone TEXT, email TEXT)");
            try { conn.createStatement().execute("ALTER TABLE patients ADD COLUMN email TEXT"); } catch (Exception ignored) {}
            conn.createStatement().execute("CREATE TABLE IF NOT EXISTS tests (id INTEGER PRIMARY KEY AUTOINCREMENT, test_name TEXT NOT NULL, test_code TEXT UNIQUE NOT NULL, category TEXT DEFAULT 'General Pathology', unit TEXT, min_range REAL, max_range REAL, description TEXT, price REAL DEFAULT 0.00, image_url TEXT)");
            // Migrate existing tables (idempotent)
            try { conn.createStatement().execute("ALTER TABLE tests ADD COLUMN description TEXT"); } catch (Exception ignored) {}
            try { conn.createStatement().execute("ALTER TABLE tests ADD COLUMN price REAL DEFAULT 0.00"); } catch (Exception ignored) {}
            try { conn.createStatement().execute("ALTER TABLE tests ADD COLUMN image_url TEXT"); } catch (Exception ignored) {}
            conn.createStatement().execute("CREATE TABLE IF NOT EXISTS samples (id INTEGER PRIMARY KEY AUTOINCREMENT, patient_id INTEGER, test_id INTEGER, status TEXT NOT NULL, collected_date TEXT DEFAULT CURRENT_TIMESTAMP)");
            conn.createStatement().execute("CREATE TABLE IF NOT EXISTS results (id INTEGER PRIMARY KEY AUTOINCREMENT, sample_id INTEGER, result_value REAL NOT NULL, abnormal_flag BOOLEAN DEFAULT 0, result_date TEXT DEFAULT CURRENT_TIMESTAMP)");
            
            // New tables for Health Packages
            conn.createStatement().execute("CREATE TABLE IF NOT EXISTS health_packages (id INTEGER PRIMARY KEY AUTOINCREMENT, package_name TEXT NOT NULL, description TEXT, price REAL NOT NULL DEFAULT 0.00)");
            conn.createStatement().execute("CREATE TABLE IF NOT EXISTS package_tests (package_id INTEGER NOT NULL, test_id INTEGER NOT NULL, PRIMARY KEY (package_id, test_id), FOREIGN KEY (package_id) REFERENCES health_packages(id) ON DELETE CASCADE, FOREIGN KEY (test_id) REFERENCES tests(id) ON DELETE CASCADE)");
            
            // New table for Authentication
            conn.createStatement().execute("CREATE TABLE IF NOT EXISTS users (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT UNIQUE NOT NULL, password_hash TEXT NOT NULL, role TEXT NOT NULL, patient_id INTEGER, FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE SET NULL)");
            
            // Insert default admin if it doesn't exist (hash is 'admin')
            try (ResultSet rs = conn.createStatement().executeQuery("SELECT count(*) FROM users WHERE username = 'admin'")) {
                if (rs.next() && rs.getInt(1) == 0) {
                    conn.createStatement().execute("INSERT INTO users (username, password_hash, role) VALUES ('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'ADMIN')");
                }
            }
        } catch (Exception e) {
            System.err.println("Could not setup SQLite tables: " + e.getMessage());
        }
    }
}
