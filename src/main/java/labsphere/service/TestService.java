package labsphere.service;

import labsphere.dao.TestCatalogDAO;
import labsphere.model.TestCatalog;

import java.util.List;

/**
 * Service class for managing the Test Catalog.
 * 
 * SEPARATION OF CONCERNS:
 * Validating the range constraints before they hit the database prevents dirty data 
 * from causing SQL constraint errors or application bugs down the line.
 */
public class TestService {
    
    private final TestCatalogDAO testCatalogDAO;

    public TestService() {
        this.testCatalogDAO = new TestCatalogDAO();
    }

    public boolean addTestCatalog(TestCatalog catalog) {
        System.out.println("[Service] Validating TestCatalog before add...");
        validateTestCatalog(catalog);
        System.out.println("[Service] TestCatalog validation passed. Calling DAO...");
        return testCatalogDAO.add(catalog);
    }

    public boolean updateTestCatalog(TestCatalog catalog) {
        if (catalog.getId() == null || catalog.getId() <= 0) {
            throw new IllegalArgumentException("Test Catalog ID is required for updating.");
        }
        validateTestCatalog(catalog);
        return testCatalogDAO.update(catalog);
    }

    public boolean deleteTestCatalog(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid Test Catalog ID.");
        }
        return testCatalogDAO.delete(id);
    }

    public TestCatalog getTestCatalog(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid Test Catalog ID.");
        }
        return testCatalogDAO.getById(id);
    }

    public List<TestCatalog> getAllTestCatalogs() {
        return testCatalogDAO.getAll();
    }

    private void validateTestCatalog(TestCatalog catalog) {
        if (catalog == null) {
            throw new IllegalArgumentException("Test Catalog cannot be null.");
        }
        if (catalog.getTestName() == null || catalog.getTestName().trim().isEmpty()) {
            throw new IllegalArgumentException("Test name is required.");
        }
        if (catalog.getTestCode() == null || catalog.getTestCode().trim().isEmpty()) {
            throw new IllegalArgumentException("Test code is required.");
        }
        if (catalog.getMinRange() != null && catalog.getMaxRange() != null) {
            if (catalog.getMinRange() > catalog.getMaxRange()) {
                throw new IllegalArgumentException("Minimum range cannot be greater than maximum range.");
            }
        }
    }
}
