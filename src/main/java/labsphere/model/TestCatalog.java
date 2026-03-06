package labsphere.model;

public class TestCatalog {
    private Integer id;
    private String testName;
    private String testCode;
    private String category;
    private String unit;
    private Double minRange;
    private Double maxRange;
    private String description;
    private Double price;
    private String imageUrl;

    public TestCatalog() {
    }

    public TestCatalog(Integer id, String testName, String testCode, String category, String unit, Double minRange, Double maxRange) {
        this.id = id;
        this.testName = testName;
        this.testCode = testCode;
        this.category = category;
        this.unit = unit;
        this.minRange = minRange;
        this.maxRange = maxRange;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getTestName() {
        return testName;
    }

    public void setTestName(String testName) {
        this.testName = testName;
    }

    public String getTestCode() {
        return testCode;
    }

    public void setTestCode(String testCode) {
        this.testCode = testCode;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public Double getMinRange() {
        return minRange;
    }

    public void setMinRange(Double minRange) {
        this.minRange = minRange;
    }

    public Double getMaxRange() {
        return maxRange;
    }

    public void setMaxRange(Double maxRange) {
        this.maxRange = maxRange;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    @Override
    public String toString() {
        return testName + " (" + testCode + ")";
    }
}
