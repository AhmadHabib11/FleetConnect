package service;

import dao.ShipmentDAO;
import dao.ShipmentDAOImpl;
import util.LoggerUtil;

public class ShipmentStatusServiceImpl implements ShipmentStatusService {
    
    private final ShipmentDAO dao;
    
    // Valid statuses
    private static final String STATUS_PENDING = "Pending";
    private static final String STATUS_IN_TRANSIT = "In-Transit";
    private static final String STATUS_DELIVERED = "Delivered";
    private static final String STATUS_CANCELLED = "Cancelled";
    
    public ShipmentStatusServiceImpl() {
        this.dao = new ShipmentDAOImpl();
    }
    
    @Override
    public boolean updateStatus(int shipmentId, String status) throws Exception {
        try {
            // Validate status is not null or empty
            if (status == null || status.trim().isEmpty()) {
                LoggerUtil.getLogger().warning("Status cannot be null or empty");
                throw new IllegalArgumentException("Status cannot be null or empty");
            }
            
            // Validate status is one of the allowed values
            if (!isValidStatus(status)) {
                LoggerUtil.getLogger().warning("Invalid status provided: " + status);
                throw new IllegalArgumentException("Invalid shipment status: " + status + 
                    ". Valid statuses are: Pending, In-Transit, Delivered, Cancelled");
            }
            
            // Call DAO to update
            boolean result = dao.updateShipmentStatus(shipmentId, status);
            
            if (result) {
                LoggerUtil.getLogger().info("Shipment " + shipmentId + " status updated to: " + status);
            } else {
                LoggerUtil.getLogger().warning("Failed to update shipment " + shipmentId + " status");
            }
            
            return result;
            
        } catch (IllegalArgumentException ex) {
            // Re-throw validation errors
            throw ex;
        } catch (Exception ex) {
            LoggerUtil.getLogger().severe("Error updating shipment status: " + ex.getMessage());
            ex.printStackTrace();
            throw ex;
        }
    }
    
    /**
     * Check if the provided status is valid
     */
    private boolean isValidStatus(String status) {
        return status.equalsIgnoreCase(STATUS_PENDING) ||
               status.equalsIgnoreCase(STATUS_IN_TRANSIT) ||
               status.equalsIgnoreCase(STATUS_DELIVERED) ||
               status.equalsIgnoreCase(STATUS_CANCELLED);
    }
}