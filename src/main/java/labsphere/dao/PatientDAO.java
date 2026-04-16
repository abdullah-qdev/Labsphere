package labsphere.dao;

import labsphere.model.Patient;
import labsphere.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    public boolean add(Patient patient) {
        String sql = "INSERT INTO patients (full_name, age, gender, phone, email) VALUES (?, ?, ?, ?, ?)";
        System.out.println("[DAO] Prepared SQL: " + sql);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, patient.getFullName());
            stmt.setObject(2, patient.getAge(), Types.INTEGER);
            stmt.setString(3, patient.getGender());
            stmt.setString(4, patient.getPhone());
            stmt.setString(5, patient.getEmail());
            
            System.out.println("[DAO] Before executeUpdate()...");
            int rowsAffected = stmt.executeUpdate();
            System.out.println("[DAO] After executeUpdate(). Rows affected: " + rowsAffected);
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        patient.setId(generatedKeys.getInt(1));
                        System.out.println("[DAO] Generated Patient ID: " + patient.getId());
                    } else {
                        // Fallback for some SQLite drivers
                        try (ResultSet rs = conn.createStatement().executeQuery("SELECT last_insert_rowid()")) {
                            if (rs.next()) {
                                patient.setId(rs.getInt(1));
                                System.out.println("[DAO] Fallback Generated Patient ID: " + patient.getId());
                            }
                        }
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[DAO] SQL Error adding patient: " + e.getMessage());
            e.printStackTrace(); // Do not swallow exceptions
        }
        return false;
    }

    public boolean update(Patient patient) {
        String sql = "UPDATE patients SET full_name = ?, age = ?, gender = ?, phone = ?, email = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, patient.getFullName());
            stmt.setObject(2, patient.getAge(), Types.INTEGER);
            stmt.setString(3, patient.getGender());
            stmt.setString(4, patient.getPhone());
            stmt.setString(5, patient.getEmail());
            stmt.setInt(6, patient.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating patient: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM patients WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting patient: " + e.getMessage());
        }
        return false;
    }

    public Patient getById(int id) {
        String sql = "SELECT id, full_name, age, gender, phone, email FROM patients WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToPatient(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching patient by ID: " + e.getMessage());
        }
        return null;
    }

    public List<Patient> getAll() {
        List<Patient> patients = new ArrayList<>();
        String sql = "SELECT id, full_name, age, gender, phone, email FROM patients";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                patients.add(mapRowToPatient(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all patients: " + e.getMessage());
        }
        return patients;
    }

    private Patient mapRowToPatient(ResultSet rs) throws SQLException {
        Patient patient = new Patient();
        patient.setId(rs.getInt("id"));
        patient.setFullName(rs.getString("full_name"));
        
        int age = rs.getInt("age");
        patient.setAge(rs.wasNull() ? null : age);
        
        patient.setGender(rs.getString("gender"));
        patient.setPhone(rs.getString("phone"));
        
        // Handle potential schema gap (if older DB didn't run the ALTER TABLE)
        try {
            patient.setEmail(rs.getString("email"));
        } catch (SQLException e) {
            // "email" column might not exist if sqlite alter table failed
            patient.setEmail(null);
        }
        
        return patient;
    }
}
