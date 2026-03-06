package labsphere.model;

import java.time.LocalDateTime;

public class Sample {
    private Integer id;
    private Integer patientId;
    private Integer testId;
    private String status; // e.g., "Collected", "In Progress", "Completed"
    private LocalDateTime collectedDate;

    public Sample() {
    }

    public Sample(Integer id, Integer patientId, Integer testId, String status, LocalDateTime collectedDate) {
        this.id = id;
        this.patientId = patientId;
        this.testId = testId;
        this.status = status;
        this.collectedDate = collectedDate;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPatientId() {
        return patientId;
    }

    public void setPatientId(Integer patientId) {
        this.patientId = patientId;
    }

    public Integer getTestId() {
        return testId;
    }

    public void setTestId(Integer testId) {
        this.testId = testId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCollectedDate() {
        return collectedDate;
    }

    public void setCollectedDate(LocalDateTime collectedDate) {
        this.collectedDate = collectedDate;
    }

    @Override
    public String toString() {
        return "Sample{" +
                "id=" + id +
                ", patientId=" + patientId +
                ", testId=" + testId +
                ", status='" + status + '\'' +
                ", collectedDate=" + collectedDate +
                '}';
    }
}
