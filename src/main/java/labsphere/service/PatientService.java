package labsphere.service;

import labsphere.dao.PatientDAO;
import labsphere.model.Patient;

import java.util.List;

/**
 * Service class for managing Patient entities.
 * 
 * WHY THIS SEPARATION IMPROVES MAINTAINABILITY:
 * By keeping business logic (validation, formatting, rules) inside the Service layer,
 * the UI remains purely focused on displaying data, and the DAO strictly handles database interactions.
 * This separation of concerns allows us to test business rules independently of the UI or DB,
 * and makes it easier to change the database or UI later without affecting the core logic.
 */
public class PatientService {
    
    private final PatientDAO patientDAO;

    public PatientService() {
        this.patientDAO = new PatientDAO();
    }

    public boolean addPatient(Patient patient) {
        System.out.println("[Service] Validating Patient before add...");
        validatePatient(patient);
        System.out.println("[Service] Patient validation passed. Calling DAO...");
        return patientDAO.add(patient);
    }

    public boolean updatePatient(Patient patient) {
        if (patient.getId() == null || patient.getId() <= 0) {
            throw new IllegalArgumentException("Patient ID is required for updating.");
        }
        validatePatient(patient);
        return patientDAO.update(patient);
    }

    public boolean deletePatient(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid Patient ID.");
        }
        return patientDAO.delete(id);
    }

    public Patient getPatient(int id) {
        if (id <= 0) {
            throw new IllegalArgumentException("Invalid Patient ID.");
        }
        return patientDAO.getById(id);
    }

    public List<Patient> getAllPatients() {
        return patientDAO.getAll();
    }

    private void validatePatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient cannot be null.");
        }
        if (patient.getFullName() == null || patient.getFullName().trim().isEmpty()) {
            throw new IllegalArgumentException("Patient full name is required.");
        }
        if (patient.getAge() != null && patient.getAge() < 0) {
            throw new IllegalArgumentException("Patient age cannot be negative.");
        }
        if (patient.getGender() != null && !patient.getGender().trim().isEmpty()) {
            String g = patient.getGender().trim().toLowerCase();
            if (!g.equals("male") && !g.equals("female") && !g.equals("other")) {
                throw new IllegalArgumentException("Gender must be Male, Female, or Other.");
            }
        }
        // Additional validations (e.g., phone format) could be added here.
    }
}
