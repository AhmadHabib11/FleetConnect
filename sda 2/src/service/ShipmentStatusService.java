package service;

public interface ShipmentStatusService {
    boolean updateStatus(int shipmentId, String status) throws Exception;
}
