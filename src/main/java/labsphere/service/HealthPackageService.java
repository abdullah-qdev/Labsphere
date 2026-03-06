package labsphere.service;

import labsphere.dao.HealthPackageDAO;
import labsphere.model.HealthPackage;
import labsphere.model.TestCatalog;

import java.util.List;

public class HealthPackageService {
    private HealthPackageDAO healthPackageDAO;

    public HealthPackageService() {
        this.healthPackageDAO = new HealthPackageDAO();
    }

    public boolean addHealthPackage(HealthPackage hp, List<Integer> testIds) {
        if (hp == null || hp.getPackageName() == null || hp.getPackageName().trim().isEmpty()) {
            throw new IllegalArgumentException("Package Name cannot be empty.");
        }
        if (hp.getPrice() == null || hp.getPrice() < 0) {
            throw new IllegalArgumentException("Price must be a positive number.");
        }
        return healthPackageDAO.add(hp, testIds);
    }

    public List<HealthPackage> getAllHealthPackages() {
        return healthPackageDAO.getAll();
    }
    
    public List<TestCatalog> getTestsForPackage(int packageId) {
        return healthPackageDAO.getTestsForPackage(packageId);
    }
    
    public boolean deleteHealthPackage(int id) {
        return healthPackageDAO.delete(id);
    }
}
