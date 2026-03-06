package labsphere.model;

import java.time.LocalDateTime;

public class TestResult {
    private Integer id;
    private Integer sampleId;
    private Double resultValue;
    private Boolean abnormalFlag;
    private LocalDateTime resultDate;

    public TestResult() {
    }

    public TestResult(Integer id, Integer sampleId, Double resultValue, Boolean abnormalFlag, LocalDateTime resultDate) {
        this.id = id;
        this.sampleId = sampleId;
        this.resultValue = resultValue;
        this.abnormalFlag = abnormalFlag;
        this.resultDate = resultDate;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getSampleId() {
        return sampleId;
    }

    public void setSampleId(Integer sampleId) {
        this.sampleId = sampleId;
    }

    public Double getResultValue() {
        return resultValue;
    }

    public void setResultValue(Double resultValue) {
        this.resultValue = resultValue;
    }

    public Boolean getAbnormalFlag() {
        return abnormalFlag;
    }

    public void setAbnormalFlag(Boolean abnormalFlag) {
        this.abnormalFlag = abnormalFlag;
    }

    public LocalDateTime getResultDate() {
        return resultDate;
    }

    public void setResultDate(LocalDateTime resultDate) {
        this.resultDate = resultDate;
    }

    @Override
    public String toString() {
        return "TestResult{" +
                "id=" + id +
                ", sampleId=" + sampleId +
                ", resultValue=" + resultValue +
                ", abnormalFlag=" + abnormalFlag +
                ", resultDate=" + resultDate +
                '}';
    }
}
