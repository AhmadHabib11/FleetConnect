package controller;

import model.MaintenanceRecord;
import service.MaintenanceService;
import service.MaintenanceServiceImpl;

import java.util.List;

public class MaintenanceController {

    private MaintenanceService service = new MaintenanceServiceImpl();

    public boolean addMaintenanceRecord(MaintenanceRecord r) {
        return service.saveRecord(r);
    }

    public boolean updateMaintenanceRecord(MaintenanceRecord r) {
        return service.updateRecord(r);
    }

    public List<MaintenanceRecord> getRecordsForVehicle(String vehicleNumber) {
        return service.getVehicleRecords(vehicleNumber);
    }
}
