package model;

public class MaintenanceRecord {
    private int id;
    private String vehicleNumber;
    private String maintenanceDate;
    private double cost;
    private String description;
    private String nextServiceDate;

    public MaintenanceRecord() {}

    public MaintenanceRecord(String vehicleNumber, String maintenanceDate, double cost,
                             String description, String nextServiceDate) {
        this.vehicleNumber = vehicleNumber;
        this.maintenanceDate = maintenanceDate;
        this.cost = cost;
        this.description = description;
        this.nextServiceDate = nextServiceDate;
    }

    public MaintenanceRecord(int id, String vehicleNumber, String maintenanceDate, double cost,
                             String description, String nextServiceDate) {
        this(vehicleNumber, maintenanceDate, cost, description, nextServiceDate);
        this.id = id;
    }

    // Getters & Setters
    public int getId() { return id; }
    public String getVehicleNumber() { return vehicleNumber; }
    public String getMaintenanceDate() { return maintenanceDate; }
    public double getCost() { return cost; }
    public String getDescription() { return description; }
    public String getNextServiceDate() { return nextServiceDate; }

    public void setId(int id) { this.id = id; }
    public void setVehicleNumber(String vehicleNumber) { this.vehicleNumber = vehicleNumber; }
    public void setMaintenanceDate(String maintenanceDate) { this.maintenanceDate = maintenanceDate; }
    public void setCost(double cost) { this.cost = cost; }
    public void setDescription(String description) { this.description = description; }
    public void setNextServiceDate(String nextServiceDate) { this.nextServiceDate = nextServiceDate; }
}
