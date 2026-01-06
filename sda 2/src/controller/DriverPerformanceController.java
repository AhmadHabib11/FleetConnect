package controller;

import model.DriverPerformance;
import service.DriverPerformanceService;

import java.util.List;

public class DriverPerformanceController {

    private final DriverPerformanceService service = new DriverPerformanceService();

    public List<DriverPerformance> fetchReport() {
        return service.getReport();
    }
}