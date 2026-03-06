package labsphere.dao;

import labsphere.model.TestResult;
import labsphere.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResultDAO {

    public boolean add(TestResult result) {
        String sql = "INSERT INTO results (sample_id, result_value, abnormal_flag, result_date) VALUES (?, ?, ?, ?)";
        System.out.println("[DAO] Prepared Result SQL: " + sql);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, result.getSampleId());
            stmt.setObject(2, result.getResultValue(), Types.DECIMAL);
            stmt.setObject(3, result.getAbnormalFlag(), Types.BOOLEAN);
            
            // Fix resultDate being null from UI
            Timestamp ts = result.getResultDate() != null ? Timestamp.valueOf(result.getResultDate()) : new Timestamp(System.currentTimeMillis());
            stmt.setTimestamp(4, ts);
            
            System.out.println("[DAO] Before Result executeUpdate()...");
            int rowsAffected = stmt.executeUpdate();
            System.out.println("[DAO] After Result executeUpdate(). Rows affected: " + rowsAffected);
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        result.setId(generatedKeys.getInt(1));
                        System.out.println("[DAO] Generated Result ID: " + result.getId());
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[DAO] SQL Error adding test result: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(TestResult result) {
        String sql = "UPDATE results SET sample_id = ?, result_value = ?, abnormal_flag = ?, result_date = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, result.getSampleId());
            stmt.setObject(2, result.getResultValue(), Types.DECIMAL);
            stmt.setObject(3, result.getAbnormalFlag(), Types.BOOLEAN);
            stmt.setTimestamp(4, result.getResultDate() != null ? Timestamp.valueOf(result.getResultDate()) : null);
            stmt.setInt(5, result.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating test result: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM results WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting test result: " + e.getMessage());
        }
        return false;
    }

    public TestResult getById(int id) {
        String sql = "SELECT id, sample_id, result_value, abnormal_flag, result_date FROM results WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToTestResult(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching test result by ID: " + e.getMessage());
        }
        return null;
    }

    public List<TestResult> getAll() {
        List<TestResult> results = new ArrayList<>();
        String sql = "SELECT id, sample_id, result_value, abnormal_flag, result_date FROM results";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                results.add(mapRowToTestResult(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all test results: " + e.getMessage());
        }
        return results;
    }

    private TestResult mapRowToTestResult(ResultSet rs) throws SQLException {
        TestResult result = new TestResult();
        result.setId(rs.getInt("id"));
        result.setSampleId(rs.getInt("sample_id"));
        
        double resValue = rs.getDouble("result_value");
        result.setResultValue(rs.wasNull() ? null : resValue);
        
        boolean abnormalFlag = rs.getBoolean("abnormal_flag");
        result.setAbnormalFlag(rs.wasNull() ? null : abnormalFlag);
        
        try {
            // Attempt standard JDBC timestamp parsing (works for MySQL)
            Timestamp resultTimestamp = rs.getTimestamp("result_date");
            result.setResultDate(resultTimestamp != null ? resultTimestamp.toLocalDateTime() : null);
        } catch (SQLException | IllegalArgumentException ex) {
            // SQLite fallback for string dates
            String dateStr = rs.getString("result_date");
            if (dateStr != null && !dateStr.isEmpty()) {
                try {
                    long epochMillis = Long.parseLong(dateStr);
                    result.setResultDate(new Timestamp(epochMillis).toLocalDateTime());
                } catch (NumberFormatException nfe) {
                    try {
                        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                        result.setResultDate(java.time.LocalDateTime.parse(dateStr, formatter));
                    } catch (Exception e) {
                        System.err.println("[DAO] Could not parse date string manually for result: " + dateStr);
                    }
                }
            }
        }
        
        return result;
    }
}
