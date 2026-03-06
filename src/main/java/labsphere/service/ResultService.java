package labsphere.service;

import labsphere.dao.ResultDAO;
import labsphere.dao.TestCatalogDAO;
import labsphere.model.TestCatalog;
import labsphere.model.TestResult;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for managing Test Results.
 * 
 * WHY THIS SEPARATION IMPROVES MAINTAINABILITY:
 * The abnormal flag calculation happens automatically here instead of depending 
 * on manual UI input or database triggers. It unifies the business rules in one place.
 * 
 * HOW ABNORMAL FLAGGING WORKS:
 * 1. Retrieve the TestCatalog entry corresponding to this result's sample.
 * 2. Get the min_range and max_range from the test configuration.
 * 3. Compare the result_value. If it's strictly less than min_range OR 
 *    strictly greater than max_range, the abnormal_flag is set to true.
 *    Otherwise, it is false.
 */
public class ResultService {
    
    private final ResultDAO resultDAO;
    private final TestCatalogDAO testCatalogDAO;

    public ResultService() {
        this.resultDAO = new ResultDAO();
        this.testCatalogDAO = new TestCatalogDAO(); // Used to fetch range and calculate abnormal flag
    }

    public boolean addResult(TestResult result, int testCatalogId) {
        validateResult(result);
        calculateAndSetAbnormalFlag(result, testCatalogId);
        
        if (result.getResultDate() == null) {
            result.setResultDate(LocalDateTime.now());
        }
        return resultDAO.add(result);
    }

    public boolean updateResult(TestResult result, int testCatalogId) {
        if (result.getId() == null || result.getId() <= 0) {
            throw new IllegalArgumentException("Test Result ID is required for updating.");
        }
        validateResult(result);
        calculateAndSetAbnormalFlag(result, testCatalogId);
        
        return resultDAO.update(result);
    }

    public boolean deleteResult(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid Test Result ID.");
        }
        return resultDAO.delete(id);
    }

    public TestResult getResult(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid Test Result ID.");
        }
        return resultDAO.getById(id);
    }

    public List<TestResult> getAllResults() {
        return resultDAO.getAll();
    }

    private void validateResult(TestResult result) {
        if (result == null) {
            throw new IllegalArgumentException("Test Result cannot be null.");
        }
        if (result.getSampleId() == null || result.getSampleId() <= 0) {
            throw new IllegalArgumentException("A valid Sample ID is required for a test result.");
        }
        if (result.getResultValue() == null) {
            throw new IllegalArgumentException("Numeric result value is required.");
        }
    }

    /**
     * Calculates the abnormal flag by comparing the result with the expected test ranges.
     */
    private void calculateAndSetAbnormalFlag(TestResult result, int testCatalogId) {
        if (testCatalogId <= 0) return;
        
        TestCatalog catalog = testCatalogDAO.getById(testCatalogId);
        if (catalog == null) {
            throw new IllegalArgumentException("Could not find Test Catalog for abnormal flag calculation.");
        }
        
        Double min = catalog.getMinRange();
        Double max = catalog.getMaxRange();
        Double val = result.getResultValue();
        
        boolean isAbnormal = false;
        if (min != null && val < min) {
            isAbnormal = true;
        }
        if (max != null && val > max) {
            isAbnormal = true;
        }
        
        result.setAbnormalFlag(isAbnormal);
    }
}
