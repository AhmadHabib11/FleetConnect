package controller;

import service.ShipmentStatusService;
import service.ShipmentStatusServiceImpl;

public class ShipmentStatusController {

    private final ShipmentStatusService service = new ShipmentStatusServiceImpl();

    public boolean updateShipmentStatus(int shipmentId, String status) {
        try {
            return service.updateStatus(shipmentId, status);
        } catch (Exception ex) {
            ex.printStackTrace();
            return false;
        }
    }
}
