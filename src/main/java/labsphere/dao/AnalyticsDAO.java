package labsphere.dao;

import labsphere.util.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class AnalyticsDAO {

    /*
     * JDBC LIFECYCLE EXPLANATION:
     * 1. CONNECT: DBConnection.getConnection() establishes a session with the database.
     * 2. PREPARE: conn.prepareStatement(sql) pre-compiles the SQL query to prevent SQL Injection.
     * 3. EXECUTE: stmt.executeQuery() runs the query and returns a ResultSet.
     * 4. CLOSE: The try-with-resources block automatically closes the ResultSet, PreparedStatement, and Connection.
     */

    public int getTotalPatients() {
        String sql = "SELECT COUNT(*) FROM patients";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Error calculating total patients: " + e.getMessage());
        }
        return 0;
    }

    public int getTotalTests() {
        String sql = "SELECT COUNT(*) FROM tests";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Error calculating total tests: " + e.getMessage());
        }
        return 0;
    }

    public int getTotalSamples() {
        String sql = "SELECT COUNT(*) FROM samples";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Error calculating total samples: " + e.getMessage());
        }
        return 0;
    }

    public int getCompletedSamples() {
        String sql = "SELECT COUNT(*) FROM samples WHERE status = 'Completed'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Error calculating completed samples: " + e.getMessage());
        }
        return 0;
    }

    public int getFlaggedResultsCount() {
        String sql = "SELECT COUNT(*) FROM results WHERE abnormal_flag = TRUE";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            System.err.println("Error calculating flagged results: " + e.getMessage());
        }
        return 0;
    }
}
