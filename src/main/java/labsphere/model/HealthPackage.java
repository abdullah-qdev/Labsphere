package labsphere.model;

public class HealthPackage {
    private Integer id;
    private String packageName;
    private String description;
    private Double price;

    public HealthPackage() {
    }

    public HealthPackage(Integer id, String packageName, String description, Double price) {
        this.id = id;
        this.packageName = packageName;
        this.description = description;
        this.price = price;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getPackageName() {
        return packageName;
    }

    public void setPackageName(String packageName) {
        this.packageName = packageName;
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

    @Override
    public String toString() {
        return packageName + " ($" + price + ")";
    }
}
