package service;

import java.util.List;
import model.MaintenanceRecord;

public interface MaintenanceService {
    boolean saveRecord(MaintenanceRecord r);
    boolean updateRecord(MaintenanceRecord r);
    List<MaintenanceRecord> getVehicleRecords(String vehicleNumber);
}
