package service;

import dao.DriverPerformanceDAO;
import dao.DriverPerformanceDAOImpl;
import model.DriverPerformance;

import java.util.List;

public class DriverPerformanceService {

    private final DriverPerformanceDAO dao = new DriverPerformanceDAOImpl();

    public List<DriverPerformance> getReport() {
        return dao.getDriverPerformance();
    }
}
