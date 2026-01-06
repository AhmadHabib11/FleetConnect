package dao;

import model.Driver;
import java.util.List;

public interface DriverDAO {
    
    boolean insertDriver(Driver driver);
    
    List<Driver> getAllDrivers();
    
    Driver getDriverByName(String name);
    
    boolean updateDriverVehicle(String name, String vehicle);
    
    boolean deleteDriver(String name);
    
    Driver getDriverById(int id);
}