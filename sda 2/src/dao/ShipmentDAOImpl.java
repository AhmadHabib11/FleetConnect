package dao;

import database.DBConnection;
import model.Shipment;
import observer.ShipmentStatusSubject;
import util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ShipmentDAOImpl implements ShipmentDAO {

    @Override
    public boolean create(Shipment s) throws Exception {
        String sql = "INSERT INTO shipments (cargo_type, weight, destination, pickup_point, status) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pst.setString(1, s.getCargoType());
            pst.setInt(2, s.getWeight());
            pst.setString(3, s.getDestination());
            pst.setString(4, s.getPickupPoint());
            pst.setString(5, s.getStatus());

            int rows = pst.executeUpdate();

            if (rows > 0) {
                ResultSet rs = pst.getGeneratedKeys();
                if (rs.next()) s.setId(rs.getInt(1));
                return true;
            }
            return false;

        } catch (SQLException ex) {
            LoggerUtil.getLogger().severe("create error: " + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public Shipment getById(int id) throws Exception {
        String sql = "SELECT * FROM shipments WHERE id = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, id);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new Shipment(
                        rs.getInt("id"),
                        rs.getString("cargo_type"),
                        rs.getInt("weight"),
                        rs.getString("destination"),
                        rs.getString("pickup_point"),
                        rs.getString("vehicle_no"),
                        rs.getString("status")
                );
            }
            return null;

        } catch (SQLException ex) {
            LoggerUtil.getLogger().severe("getById error: " + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public List<Shipment> getUnallocated() throws Exception {
        String sql = "SELECT * FROM shipments WHERE vehicle_no IS NULL";

        List<Shipment> list = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                list.add(new Shipment(
                        rs.getInt("id"),
                        rs.getString("cargo_type"),
                        rs.getInt("weight"),
                        rs.getString("destination"),
                        rs.getString("pickup_point"),
                        null,
                        rs.getString("status")
                ));
            }
            return list;

        } catch (SQLException ex) {
            LoggerUtil.getLogger().severe("getUnallocated error: " + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public boolean update(Shipment s) throws Exception {
        String sql = "UPDATE shipments SET cargo_type=?, weight=?, destination=?, pickup_point=?, vehicle_no=?, status=? WHERE id=?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, s.getCargoType());
            pst.setInt(2, s.getWeight());
            pst.setString(3, s.getDestination());
            pst.setString(4, s.getPickupPoint());
            pst.setString(5, s.getVehicleNo());
            pst.setString(6, s.getStatus());
            pst.setInt(7, s.getId());

            return pst.executeUpdate() > 0;

        } catch (SQLException ex) {
            LoggerUtil.getLogger().severe("update error: " + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public boolean delete(int id) throws Exception {
        String sql = "DELETE FROM shipments WHERE id=?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setInt(1, id);
            return pst.executeUpdate() > 0;

        } catch (SQLException ex) {
            LoggerUtil.getLogger().severe("delete error: " + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public boolean allocateShipment(int shipmentId, String vehicleNo) throws Exception {
        String sql = "UPDATE shipments SET vehicle_no=? WHERE id=?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, vehicleNo);
            pst.setInt(2, shipmentId);

            return pst.executeUpdate() > 0;

        } catch (SQLException ex) {
            LoggerUtil.getLogger().severe("allocateShipment error: " + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public boolean updateShipmentStatus(int shipmentId, String status) throws Exception {
        // First, get the old status and driver info
        String oldStatus = null;
        String driverName = "Unknown Driver";
        
        String getInfoSql = "SELECT s.status, v.driver_name " +
                           "FROM shipments s " +
                           "LEFT JOIN vehicles v ON s.vehicle_no = v.registration_number " +
                           "WHERE s.id = ?";
        
        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(getInfoSql)) {
            
            pst.setInt(1, shipmentId);
            ResultSet rs = pst.executeQuery();
            
            if (rs.next()) {
                oldStatus = rs.getString("status");
                String driver = rs.getString("driver_name");
                if (driver != null) {
                    driverName = driver;
                }
            }
        }
        
        // Now update the status
        String sql1 = "UPDATE shipments SET status=? WHERE id=?";
        String sql2 = "UPDATE vehicles SET shipment_status='Available' " +
                      "WHERE registration_number = (SELECT vehicle_no FROM shipments WHERE id=? AND vehicle_no IS NOT NULL)";

        Connection conn = null;
        try {
            conn = DBConnection.getInstance().getConnection();  
            conn.setAutoCommit(false);

            // 1. Update shipment status
            try (PreparedStatement pst1 = conn.prepareStatement(sql1)) {
                pst1.setString(1, status);
                pst1.setInt(2, shipmentId);
                int rows = pst1.executeUpdate();

                if (rows == 0) {
                    conn.rollback();
                    LoggerUtil.getLogger().warning("No shipment found with ID: " + shipmentId);
                    return false;
                }
            }

            // 2. Free vehicle when Delivered/Cancelled
            if (status.equalsIgnoreCase("Delivered") || status.equalsIgnoreCase("Cancelled")) {
                try (PreparedStatement pst2 = conn.prepareStatement(sql2)) {
                    pst2.setInt(1, shipmentId);
                    pst2.executeUpdate();
                }
            }

            conn.commit();
            
            // 3. NOTIFY OBSERVERS - This is the Observer Pattern implementation
            if (oldStatus != null && !oldStatus.equals(status)) {
                ShipmentStatusSubject.getInstance().notifyStatusChange(
                    shipmentId, oldStatus, status, driverName
                );
            }
            
            return true;

        } catch (SQLException ex) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ignore) {}
            }
            throw ex;

        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException ignore) {}
            }
        }
    }

    @Override
    public List<Shipment> getActiveShipments() throws Exception {
        List<Shipment> list = new ArrayList<>();
        String sql = "SELECT * FROM shipments WHERE status != 'Delivered' AND status != 'Cancelled'";

        try (Connection con = DBConnection.getInstance().getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Shipment s = new Shipment();
                s.setId(rs.getInt("id"));
                s.setCargoType(rs.getString("cargo_type"));
                s.setWeight(rs.getInt("weight"));
                s.setDestination(rs.getString("destination"));
                s.setPickupPoint(rs.getString("pickup_point"));
                s.setVehicleNo(rs.getString("vehicle_no"));
                s.setStatus(rs.getString("status"));

                list.add(s);
            }
        }
        return list;
    }

    @Override
    public List<Shipment> getAllShipments() throws Exception {
        String sql = "SELECT * FROM shipments";

        List<Shipment> list = new ArrayList<>();

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Shipment s = new Shipment(
                        rs.getInt("id"),
                        rs.getString("cargo_type"),
                        rs.getInt("weight"),
                        rs.getString("destination"),
                        rs.getString("pickup_point"),
                        rs.getString("vehicle_no"),
                        rs.getString("status")
                );

                list.add(s);
            }
        }
        return list;
    }

    @Override
    public List<Shipment> getShipmentsByDriver(String driverName) {
        List<Shipment> list = new ArrayList<>();

        String sql =
            "SELECT s.* FROM shipments s " +
            "JOIN vehicles v ON s.vehicle_no = v.registration_number " +
            "WHERE v.driver_name = ?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, driverName);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Shipment s = new Shipment(
                    rs.getInt("id"),
                    rs.getString("cargo_type"),
                    rs.getInt("weight"),
                    rs.getString("destination"),
                    rs.getString("pickup_point"),
                    rs.getString("vehicle_no"),
                    rs.getString("status")
                );

                s.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(s);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}