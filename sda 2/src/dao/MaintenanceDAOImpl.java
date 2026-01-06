package dao;

import database.DBConnection;
import model.MaintenanceRecord;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MaintenanceDAOImpl implements MaintenanceDAO {

	@Override
	public boolean insertRecord(MaintenanceRecord r) {
	    String sql = "INSERT INTO maintenance_records "
	            + "(vehicle_number, maintenance_date, cost, description, next_service_date) "
	            + "VALUES (?, ?, ?, ?, ?)";

	    try (Connection conn = DBConnection.getInstance().getConnection();
	         PreparedStatement pst = conn.prepareStatement(sql)) {

	        pst.setString(1, r.getVehicleNumber());

	        // Convert UI String date → SQL DATE
	        pst.setDate(2, java.sql.Date.valueOf(r.getMaintenanceDate()));

	        pst.setDouble(3, r.getCost());
	        pst.setString(4, r.getDescription());

	        if (r.getNextServiceDate() == null || r.getNextServiceDate().trim().isEmpty()) {
	            pst.setNull(5, java.sql.Types.DATE);
	        } else {
	            pst.setDate(5, java.sql.Date.valueOf(r.getNextServiceDate()));
	        }

	        return pst.executeUpdate() > 0;

	    } catch (Exception e) {
	        e.printStackTrace();
	        return false;
	    }
	}


    @Override
    public boolean updateRecord(MaintenanceRecord r) {
        String sql = "UPDATE maintenance_records SET "
                + "maintenance_date=?, cost=?, description=?, next_service_date=? "
                + "WHERE id=?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, r.getMaintenanceDate());
            pst.setDouble(2, r.getCost());
            pst.setString(3, r.getDescription());
            pst.setString(4, r.getNextServiceDate());
            pst.setInt(5, r.getId());

            return pst.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    @Override
    public List<MaintenanceRecord> getRecordsByVehicle(String vehicleNumber) {
        List<MaintenanceRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM maintenance_records WHERE vehicle_number=? ORDER BY maintenance_date DESC";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, vehicleNumber);
            ResultSet rs = pst.executeQuery();

            while (rs.next()) {
                list.add(new MaintenanceRecord(
                        rs.getInt("id"),
                        rs.getString("vehicle_number"),
                        rs.getString("maintenance_date"),
                        rs.getDouble("cost"),
                        rs.getString("description"),
                        rs.getString("next_service_date")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }

    @Override
    public List<MaintenanceRecord> getAllRecords() {
        List<MaintenanceRecord> list = new ArrayList<>();
        String sql = "SELECT * FROM maintenance_records ORDER BY created_at DESC";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                list.add(new MaintenanceRecord(
                        rs.getInt("id"),
                        rs.getString("vehicle_number"),
                        rs.getString("maintenance_date"),
                        rs.getDouble("cost"),
                        rs.getString("description"),
                        rs.getString("next_service_date")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
