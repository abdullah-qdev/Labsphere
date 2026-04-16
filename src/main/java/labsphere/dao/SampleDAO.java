package labsphere.dao;

import labsphere.model.Sample;
import labsphere.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SampleDAO {

    public boolean add(Sample sample) {
        String sql = "INSERT INTO samples (patient_id, test_id, status, collected_date) VALUES (?, ?, ?, ?)";
        System.out.println("[DAO] Prepared Sample SQL: " + sql);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setInt(1, sample.getPatientId());
            stmt.setInt(2, sample.getTestId());
            stmt.setString(3, sample.getStatus());
            
            // Fix collectedDate being null from UI
            Timestamp ts = sample.getCollectedDate() != null ? Timestamp.valueOf(sample.getCollectedDate()) : new Timestamp(System.currentTimeMillis());
            stmt.setTimestamp(4, ts);
            
            System.out.println("[DAO] Before Sample executeUpdate()...");
            int rowsAffected = stmt.executeUpdate();
            System.out.println("[DAO] After Sample executeUpdate(). Rows affected: " + rowsAffected);
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        sample.setId(generatedKeys.getInt(1));
                        System.out.println("[DAO] Generated Sample ID: " + sample.getId());
                    } else {
                        // Fallback for some SQLite drivers
                        try (ResultSet rs = conn.createStatement().executeQuery("SELECT last_insert_rowid()")) {
                            if (rs.next()) {
                                sample.setId(rs.getInt(1));
                                System.out.println("[DAO] Fallback Generated Sample ID: " + sample.getId());
                            }
                        }
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[DAO] SQL Error adding sample: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean update(Sample sample) {
        String sql = "UPDATE samples SET patient_id = ?, test_id = ?, status = ?, collected_date = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, sample.getPatientId());
            stmt.setInt(2, sample.getTestId());
            stmt.setString(3, sample.getStatus());
            stmt.setTimestamp(4, sample.getCollectedDate() != null ? Timestamp.valueOf(sample.getCollectedDate()) : null);
            stmt.setInt(5, sample.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating sample: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM samples WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting sample: " + e.getMessage());
        }
        return false;
    }

    public Sample getById(int id) {
        String sql = "SELECT id, patient_id, test_id, status, collected_date FROM samples WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToSample(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching sample by ID: " + e.getMessage());
        }
        return null;
    }

    public List<Sample> getAll() {
        List<Sample> samples = new ArrayList<>();
        String sql = "SELECT id, patient_id, test_id, status, collected_date FROM samples";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                samples.add(mapRowToSample(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all samples: " + e.getMessage());
        }
        return samples;
    }

    private Sample mapRowToSample(ResultSet rs) throws SQLException {
        Sample sample = new Sample();
        sample.setId(rs.getInt("id"));
        sample.setPatientId(rs.getInt("patient_id"));
        sample.setTestId(rs.getInt("test_id"));
        sample.setStatus(rs.getString("status"));
        
        try {
            // Attempt standard JDBC timestamp parsing (works for MySQL)
            Timestamp collectedTimestamp = rs.getTimestamp("collected_date");
            sample.setCollectedDate(collectedTimestamp != null ? collectedTimestamp.toLocalDateTime() : null);
        } catch (SQLException | IllegalArgumentException ex) {
            // SQLite stored DATETIME might come back as numeric string (e.g. 1772649516329) or ISO TEXT
            String dateStr = rs.getString("collected_date");
            if (dateStr != null && !dateStr.isEmpty()) {
                try {
                    // Try parsing as long epoch milliseconds
                    long epochMillis = Long.parseLong(dateStr);
                    sample.setCollectedDate(new Timestamp(epochMillis).toLocalDateTime());
                } catch (NumberFormatException nfe) {
                    try {
                        // Try to parse standard SQLite datetime string: 'YYYY-MM-DD HH:MM:SS'
                        java.time.format.DateTimeFormatter formatter = java.time.format.DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
                        sample.setCollectedDate(java.time.LocalDateTime.parse(dateStr, formatter));
                    } catch (Exception e) {
                        System.err.println("[DAO] Could not parse date string manually: " + dateStr);
                    }
                }
            }
        }
        
        return sample;
    }
}
