package labsphere.dao;

import labsphere.model.TestCatalog;
import labsphere.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TestCatalogDAO {

    public boolean add(TestCatalog testCatalog) {
        String sql = "INSERT INTO tests (test_name, test_code, category, unit, min_range, max_range, description, price, image_url) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        System.out.println("[DAO] Prepared SQL: " + sql);
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            stmt.setString(1, testCatalog.getTestName());
            stmt.setString(2, testCatalog.getTestCode());
            stmt.setString(3, testCatalog.getCategory() != null ? testCatalog.getCategory() : "General Pathology");
            stmt.setString(4, testCatalog.getUnit());
            stmt.setObject(5, testCatalog.getMinRange(), Types.DECIMAL);
            stmt.setObject(6, testCatalog.getMaxRange(), Types.DECIMAL);
            stmt.setString(7, testCatalog.getDescription());
            stmt.setObject(8, testCatalog.getPrice(), Types.DECIMAL);
            stmt.setString(9, testCatalog.getImageUrl());
            
            System.out.println("[DAO] Before executeUpdate()...");
            int rowsAffected = stmt.executeUpdate();
            System.out.println("[DAO] After executeUpdate(). Rows affected: " + rowsAffected);
            
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        testCatalog.setId(generatedKeys.getInt(1));
                        System.out.println("[DAO] Generated ID: " + testCatalog.getId());
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[DAO] SQL Error adding test catalog: " + e.getMessage());
            e.printStackTrace(); // Do not swallow exceptions
        }
        return false;
    }

    public boolean update(TestCatalog testCatalog) {
        String sql = "UPDATE tests SET test_name = ?, test_code = ?, category = ?, unit = ?, min_range = ?, max_range = ?, description = ?, price = ?, image_url = ? WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, testCatalog.getTestName());
            stmt.setString(2, testCatalog.getTestCode());
            stmt.setString(3, testCatalog.getCategory() != null ? testCatalog.getCategory() : "General Pathology");
            stmt.setString(4, testCatalog.getUnit());
            stmt.setObject(5, testCatalog.getMinRange(), Types.DECIMAL);
            stmt.setObject(6, testCatalog.getMaxRange(), Types.DECIMAL);
            stmt.setString(7, testCatalog.getDescription());
            stmt.setObject(8, testCatalog.getPrice(), Types.DECIMAL);
            stmt.setString(9, testCatalog.getImageUrl());
            stmt.setInt(10, testCatalog.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating test catalog: " + e.getMessage());
        }
        return false;
    }

    public boolean delete(int id) {
        String sql = "DELETE FROM tests WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error deleting test catalog: " + e.getMessage());
        }
        return false;
    }

    public TestCatalog getById(int id) {
        String sql = "SELECT id, test_name, test_code, category, unit, min_range, max_range, description, price, image_url FROM tests WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRowToTestCatalog(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching test catalog by ID: " + e.getMessage());
        }
        return null;
    }

    public List<TestCatalog> getAll() {
        List<TestCatalog> testCatalogs = new ArrayList<>();
        String sql = "SELECT id, test_name, test_code, category, unit, min_range, max_range, description, price, image_url FROM tests";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                testCatalogs.add(mapRowToTestCatalog(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all test catalogs: " + e.getMessage());
        }
        return testCatalogs;
    }

    private TestCatalog mapRowToTestCatalog(ResultSet rs) throws SQLException {
        TestCatalog catalog = new TestCatalog();
        catalog.setId(rs.getInt("id"));
        catalog.setTestName(rs.getString("test_name"));
        catalog.setTestCode(rs.getString("test_code"));
        catalog.setCategory(rs.getString("category"));
        catalog.setUnit(rs.getString("unit"));
        
        double minRange = rs.getDouble("min_range");
        catalog.setMinRange(rs.wasNull() ? null : minRange);
        
        double maxRange = rs.getDouble("max_range");
        catalog.setMaxRange(rs.wasNull() ? null : maxRange);
        
        try { catalog.setDescription(rs.getString("description")); } catch (SQLException e) {}
        try { double p = rs.getDouble("price"); catalog.setPrice(rs.wasNull() ? null : p); } catch (SQLException e) {}
        try { catalog.setImageUrl(rs.getString("image_url")); } catch (SQLException e) {}
        
        return catalog;
    }
}
