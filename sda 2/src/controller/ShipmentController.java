package controller;

import model.Shipment;
import model.Vehicle;
import service.ShipmentService;
import service.ShipmentServiceImpl;
import util.LoggerUtil;

import javax.swing.JComboBox;
import javax.swing.table.DefaultTableModel;

import dao.ShipmentDAO;
import dao.ShipmentDAOImpl;
import dao.VehicleDAO;
import dao.VehicleDAOImpl;

import java.util.List;

public class ShipmentController {

    private final ShipmentService service = new ShipmentServiceImpl();

    public boolean createShipment(String cargo, String weightText, String destination, String pickup) {
        try {
            int weight = Integer.parseInt(weightText.trim());
            Shipment s = new Shipment(cargo.trim(), weight, destination.trim(), pickup.trim());
            return service.createShipment(s);

        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Weight must be a whole number");
        } catch (Exception ex) {
            LoggerUtil.getLogger().severe("createShipment: " + ex.getMessage());
            return false;
        }
    }

    public List<Shipment> getUnallocatedShipments() {
        try {
            return service.getUnallocatedShipments();
        } catch (Exception ex) {
            return java.util.Collections.emptyList();
        }
    }

    // NEW — Get shipments for Update Status screen
    public List<Shipment> getActiveShipments() {
        try {
            return service.getActiveShipments();
        } catch (Exception ex) {
            LoggerUtil.getLogger().severe("getActiveShipments failed: " + ex.getMessage());
            return java.util.Collections.emptyList();
        }
    }

    // Fill JTable with active shipments
    public void loadActiveShipmentsIntoTable(DefaultTableModel model) {

        model.setRowCount(0);
        List<Shipment> list = getActiveShipments();

        for (Shipment s : list) {
            model.addRow(new Object[]{
                    s.getId(),
                    s.getCargoType(),
                    s.getPickupPoint(),
                    s.getDestination(),
                    s.getStatus()
            });
        }
    }

    // Update status
    public boolean updateShipmentStatus(int shipmentId, String status) {
        try {
            return service.updateShipmentStatus(shipmentId, status);
        } catch (Exception e) {
            LoggerUtil.getLogger().warning("updateShipmentStatus: " + e.getMessage());
            return false;
        }
    }
    
    public void loadUnallocatedShipments(JComboBox<String> combo) {
        try {
            List<Shipment> list = service.getUnallocatedShipments();

            combo.removeAllItems();

            if (list.isEmpty()) {
                combo.addItem("No unallocated shipments available");
                return;
            }

            for (Shipment s : list) {
                String text = "ID-" + s.getId() + " | " + s.getCargoType() +
                        " | " + s.getWeight() + "kg | To: " + s.getDestination();
                combo.addItem(text);
            }

        } catch (Exception ex) {
            combo.removeAllItems();
            combo.addItem("Failed to load shipments");
        }
    }
    
    public void loadAvailableVehicles(DefaultTableModel model) {
        try {
            VehicleDAO vdao = new VehicleDAOImpl();
            List<Vehicle> list = vdao.getAvailableVehicles();  // ensure DAO has this

            model.setRowCount(0);

            for (Vehicle v : list) {
                model.addRow(new Object[]{
                        v.getRegistrationNumber(),
                        v.getModel(),
                        v.getCapacity(),
                        v.getShipmentStatus()
                });
            }

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public boolean allocateShipment(int shipmentId, String vehicleNo) {
        try {

            ShipmentDAO sdao = new ShipmentDAOImpl();
            VehicleDAO vdao = new VehicleDAOImpl();

            // Update shipment with vehicle
            boolean ok1 = sdao.allocateShipment(shipmentId, vehicleNo);

            // Mark vehicle as busy
            boolean ok2 = vdao.updateShipmentStatus(vehicleNo, "Busy");

            return ok1 && ok2;

        } catch (Exception ex) {
            LoggerUtil.getLogger().severe("Allocation failed: " + ex.getMessage());
            return false;
        }
    }
    
    public void loadRevenueReport(DefaultTableModel model) {
        try {
            List<Shipment> list = service.getAllShipments();

            model.setRowCount(0);
            int totalRevenue = 0;

            for (Shipment s : list) {
                int revenue = s.getWeight() * 50;  // base rate

                totalRevenue += revenue;

                model.addRow(new Object[]{
                        s.getId(),
                        s.getCargoType(),
                        s.getWeight(),
                        s.getDestination(),
                        revenue + " Rs"
                });
            }

            // Add summary row
            model.addRow(new Object[]{"", "", "", "Total:", totalRevenue + " Rs"});

        } catch (Exception e) {
            e.printStackTrace();
        }
    }



}
