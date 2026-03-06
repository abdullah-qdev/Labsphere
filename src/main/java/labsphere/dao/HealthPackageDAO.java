package labsphere.dao;

import labsphere.model.HealthPackage;
import labsphere.model.TestCatalog;
import labsphere.util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HealthPackageDAO {

    public boolean add(HealthPackage hp, List<Integer> testIds) {
        String sql = "INSERT INTO health_packages (package_name, description, price) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false); // transaction
            
            try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                stmt.setString(1, hp.getPackageName());
                stmt.setString(2, hp.getDescription());
                stmt.setDouble(3, hp.getPrice() != null ? hp.getPrice() : 0.0);
                
                int rowsAffected = stmt.executeUpdate();
                if (rowsAffected > 0) {
                    try (ResultSet keys = stmt.getGeneratedKeys()) {
                        if (keys.next()) {
                            hp.setId(keys.getInt(1));
                        }
                    }
                    
                    if (testIds != null && !testIds.isEmpty()) {
                        String linkSql = "INSERT INTO package_tests (package_id, test_id) VALUES (?, ?)";
                        try (PreparedStatement linkStmt = conn.prepareStatement(linkSql)) {
                            for (Integer testId : testIds) {
                                linkStmt.setInt(1, hp.getId());
                                linkStmt.setInt(2, testId);
                                linkStmt.addBatch();
                            }
                            linkStmt.executeBatch();
                        }
                    }
                    conn.commit();
                    return true;
                }
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.err.println("Error adding health package: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public List<HealthPackage> getAll() {
        List<HealthPackage> packages = new ArrayList<>();
        String sql = "SELECT id, package_name, description, price FROM health_packages";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            
            while (rs.next()) {
                HealthPackage hp = new HealthPackage();
                hp.setId(rs.getInt("id"));
                hp.setPackageName(rs.getString("package_name"));
                hp.setDescription(rs.getString("description"));
                hp.setPrice(rs.getDouble("price"));
                packages.add(hp);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching health packages: " + e.getMessage());
        }
        return packages;
    }
    
    public List<TestCatalog> getTestsForPackage(int packageId) {
        List<TestCatalog> tests = new ArrayList<>();
        String sql = "SELECT t.id, t.test_name, t.test_code, t.category, t.unit, t.min_range, t.max_range " +
                     "FROM tests t " +
                     "JOIN package_tests pt ON t.id = pt.test_id " +
                     "WHERE pt.package_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, packageId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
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
                    tests.add(catalog);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error fetching tests for package: " + e.getMessage());
        }
        return tests;
    }
    
    public boolean delete(int id) {
        String sql = "DELETE FROM health_packages WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
             System.err.println("Error deleting health package: " + e.getMessage());
        }
        return false;
    }
}
