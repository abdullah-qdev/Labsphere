package labsphere.service;

import labsphere.dao.SampleDAO;
import labsphere.model.Sample;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Service class for managing Patient Samples.
 */
public class SampleService {
    
    private final SampleDAO sampleDAO;

    public SampleService() {
        this.sampleDAO = new SampleDAO();
    }

    public boolean addSample(Sample sample) {
        validateSample(sample);
        if (sample.getCollectedDate() == null) {
            sample.setCollectedDate(LocalDateTime.now());
        }
        return sampleDAO.add(sample);
    }

    public boolean updateSample(Sample sample) {
        if (sample.getId() == null || sample.getId() <= 0) {
            throw new IllegalArgumentException("Sample ID is required for updating.");
        }
        validateSample(sample);
        return sampleDAO.update(sample);
    }

    public boolean deleteSample(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid Sample ID.");
        }
        return sampleDAO.delete(id);
    }

    public Sample getSample(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid Sample ID.");
        }
        return sampleDAO.getById(id);
    }

    public List<Sample> getAllSamples() {
        return sampleDAO.getAll();
    }

    private void validateSample(Sample sample) {
        if (sample == null) {
            throw new IllegalArgumentException("Sample cannot be null.");
        }
        if (sample.getPatientId() == null || sample.getPatientId() <= 0) {
            throw new IllegalArgumentException("A valid Patient ID is required for a sample.");
        }
        if (sample.getTestId() == null || sample.getTestId() <= 0) {
            throw new IllegalArgumentException("A valid Test ID is required for a sample.");
        }
        if (sample.getStatus() == null || sample.getStatus().trim().isEmpty()) {
            throw new IllegalArgumentException("Sample status is required.");
        }
        
        String s = sample.getStatus().trim();
        if (!s.equalsIgnoreCase("Collected") && 
            !s.equalsIgnoreCase("In Progress") && 
            !s.equalsIgnoreCase("Completed") &&
            !s.equalsIgnoreCase("Pending Collection")) {
            throw new IllegalArgumentException("Invalid sample status. Must be 'Pending Collection', 'Collected', 'In Progress', or 'Completed'.");
        }
    }
}
