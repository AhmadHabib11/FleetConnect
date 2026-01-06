package dao;

import model.DriverPerformance;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

import database.DBConnection;

public class DriverPerformanceDAOImpl implements DriverPerformanceDAO {

    @Override
    public List<DriverPerformance> getDriverPerformance() {
        List<DriverPerformance> list = new ArrayList<>();

        String sql = """
            SELECT d.name AS driver_name,
                   COUNT(s.id) AS total_trips,
                   SUM(CASE WHEN s.status = 'Delivered' THEN 1 ELSE 0 END) AS on_time,
                   SUM(CASE WHEN s.status = 'Delayed' THEN 1 ELSE 0 END) AS delayed
            FROM drivers d
            LEFT JOIN vehicles v ON v.driver_name = d.name
            LEFT JOIN shipments s ON s.vehicle_no = v.registration_number
            GROUP BY d.name
        """;

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                list.add(new DriverPerformance(
                        rs.getString("driver_name"),
                        rs.getInt("total_trips"),
                        rs.getInt("on_time"),
                        rs.getInt("delayed")
                ));
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        return list;
    }
}
