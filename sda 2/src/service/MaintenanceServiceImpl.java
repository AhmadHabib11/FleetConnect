package service;

import dao.MaintenanceDAO;
import dao.MaintenanceDAOImpl;
import model.MaintenanceRecord;

import java.util.List;

public class MaintenanceServiceImpl implements MaintenanceService {

    private MaintenanceDAO dao = new MaintenanceDAOImpl();

    @Override
    public boolean saveRecord(MaintenanceRecord r) {
        return dao.insertRecord(r);
    }

    @Override
    public boolean updateRecord(MaintenanceRecord r) {
        return dao.updateRecord(r);
    }

    @Override
    public List<MaintenanceRecord> getVehicleRecords(String vehicleNumber) {
        return dao.getRecordsByVehicle(vehicleNumber);
    }
}
