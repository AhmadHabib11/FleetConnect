package dao;

import java.util.List;
import model.MaintenanceRecord;

public interface MaintenanceDAO {
    boolean insertRecord(MaintenanceRecord record);
    boolean updateRecord(MaintenanceRecord record);
    List<MaintenanceRecord> getRecordsByVehicle(String vehicleNumber);
    List<MaintenanceRecord> getAllRecords();
}
