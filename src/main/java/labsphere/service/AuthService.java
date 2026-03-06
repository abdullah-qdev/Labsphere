package labsphere.service;

import labsphere.dao.AuthDAO;
import labsphere.dao.PatientDAO;
import labsphere.model.Patient;
import labsphere.model.User;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class AuthService {
    
    private AuthDAO authDAO;
    private PatientDAO patientDAO;

    public AuthService() {
        this.authDAO = new AuthDAO();
        this.patientDAO = new PatientDAO();
    }

    public User login(String username, String password) {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            return null;
        }
        
        String hash = hashPassword(password);
        return authDAO.authenticate(username, hash);
    }
    
    public boolean register(String username, String password, String fullName, Integer age, String gender, String phone, String email) throws Exception {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new Exception("Username and password are required.");
        }
        
        if (authDAO.checkUsernameExists(username)) {
            throw new Exception("Username already exists.");
        }
        
        // As per the plan, mapping a new User to a brand new Patient record
        Patient patient = new Patient();
        patient.setFullName(fullName);
        patient.setAge(age);
        patient.setGender(gender);
        patient.setPhone(phone);
        patient.setEmail(email);
        
        // This relies on PatientDAO actually setting the auto-generated ID back into the patient object
        if (!patientDAO.add(patient)) {
            throw new Exception("Failed to map base patient profile for user.");
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(hashPassword(password));
        user.setRole("PATIENT");
        user.setPatientId(patient.getId());
        
        return authDAO.registerPatientUser(user);
    }

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedhash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return bytesToHex(encodedhash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 algorithm not found", e);
        }
    }
    
    private static String bytesToHex(byte[] hash) {
        StringBuilder hexString = new StringBuilder(2 * hash.length);
        for (int i = 0; i < hash.length; i++) {
            String hex = Integer.toHexString(0xff & hash[i]);
            if(hex.length() == 1) {
                hexString.append('0');
            }
            hexString.append(hex);
        }
        return hexString.toString();
    }
}
