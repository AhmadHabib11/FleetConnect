package service;

import dao.ShipmentDAO;
import dao.ShipmentDAOImpl;
import model.Shipment;

import java.util.List;

public class ShipmentServiceImpl implements ShipmentService {

    private final ShipmentDAO dao;

    public ShipmentServiceImpl() {
        this.dao = new ShipmentDAOImpl();
    }

    @Override
    public boolean createShipment(Shipment s) throws Exception {
        return dao.create(s);
    }

    @Override
    public Shipment getShipmentById(int id) throws Exception {
        return dao.getById(id);
    }

    @Override
    public List<Shipment> getUnallocatedShipments() throws Exception {
        return dao.getUnallocated();
    }

    @Override
    public boolean updateShipment(Shipment s) throws Exception {
        return dao.update(s);
    }

    @Override
    public boolean deleteShipment(int id) throws Exception {
        return dao.delete(id);
    }

    @Override
    public List<Shipment> getActiveShipments() throws Exception {
        return dao.getActiveShipments();
    }

    @Override
    public boolean updateShipmentStatus(int shipmentId, String status) throws Exception {
        return dao.updateShipmentStatus(shipmentId, status);
    }

    @Override
    public List<Shipment> getAllShipments() throws Exception {
        return dao.getAllShipments();
    }

    // NEW - get shipments for a specific driver
    @Override
    public List<Shipment> getShipmentsByDriver(String driverName) throws Exception {
        return dao.getShipmentsByDriver(driverName);
    }
}
