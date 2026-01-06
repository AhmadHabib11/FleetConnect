package dao;

import database.DBConnection;
import model.Driver;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DriverDAOImpl implements DriverDAO {

    @Override
    public boolean insertDriver(Driver driver) {
        String sql = "INSERT INTO drivers (name, cnic, license_no, experience, working_hours, vehicle_assigned) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, driver.getName());
            pst.setString(2, driver.getCnic());
            pst.setString(3, driver.getLicenseNo());
            pst.setInt(4, driver.getExperience());
            pst.setInt(5, driver.getWorkingHours());
            pst.setString(6, driver.getAssignedVehicle());

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<Driver> getAllDrivers() {
        List<Driver> drivers = new ArrayList<>();
        String sql = "SELECT * FROM drivers";

        try (Connection conn = DBConnection.getInstance().getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                drivers.add(new Driver(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("cnic"),
                        rs.getString("license_no"),
                        rs.getInt("experience"),
                        rs.getInt("working_hours"),
                        rs.getString("vehicle_assigned")
                ));
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return drivers;
    }

    @Override
    public Driver getDriverByName(String name) {
        String sql = "SELECT * FROM drivers WHERE name = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, name);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new Driver(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("cnic"),
                        rs.getString("license_no"),
                        rs.getInt("experience"),
                        rs.getInt("working_hours"),
                        rs.getString("vehicle_assigned")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public Driver getDriverById(int id) {
        String sql = "SELECT * FROM drivers WHERE id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new Driver(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("cnic"),
                        rs.getString("license_no"),
                        rs.getInt("experience"),
                        rs.getInt("working_hours"),
                        rs.getString("vehicle_assigned")
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    @Override
    public boolean updateDriverVehicle(String name, String vehicle) {
        String sql = "UPDATE drivers SET vehicle_assigned = ? WHERE name = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, vehicle);
            pst.setString(2, name);

            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public boolean deleteDriver(String name) {
        String sql = "DELETE FROM drivers WHERE name = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, name);
            return pst.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
}
