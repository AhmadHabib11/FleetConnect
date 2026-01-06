package model;

import java.sql.Timestamp;

public class Shipment {

    private int id;
    private String cargoType;
    private int weight;
    private String destination;
    private String pickupPoint;
    private String vehicleNo;
    private String status;
    private Timestamp createdAt;

    public Shipment() {}

    public Shipment(int id, String cargoType, int weight,
                    String destination, String pickupPoint,
                    String vehicleNo, String status) {
        this.id = id;
        this.cargoType = cargoType;
        this.weight = weight;
        this.destination = destination;
        this.pickupPoint = pickupPoint;
        this.vehicleNo = vehicleNo;
        this.status = status;
    }

    public Shipment(String cargoType, int weight,
                    String destination, String pickupPoint) {
        this.cargoType = cargoType;
        this.weight = weight;
        this.destination = destination;
        this.pickupPoint = pickupPoint;
        this.status = "Pending";
    }

    // Getters
    public int getId() { return id; }
    public String getCargoType() { return cargoType; }
    public int getWeight() { return weight; }
    public String getDestination() { return destination; }
    public String getPickupPoint() { return pickupPoint; }
    public String getVehicleNo() { return vehicleNo; }
    public String getStatus() { return status; }
    public Timestamp getCreatedAt() { return createdAt; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setCargoType(String cargoType) { this.cargoType = cargoType; }
    public void setWeight(int weight) { this.weight = weight; }
    public void setDestination(String destination) { this.destination = destination; }
    public void setPickupPoint(String pickupPoint) { this.pickupPoint = pickupPoint; }
    public void setVehicleNo(String vehicleNo) { this.vehicleNo = vehicleNo; }
    public void setStatus(String status) { this.status = status; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return "ID-" + id + " | " + cargoType + " | " + weight + "kg | To: " + destination + " | Status: " + status;
    }
}
