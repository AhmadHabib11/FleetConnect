package dao;

import database.DBConnection;
import model.Route;
import util.LoggerUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RouteDAOImpl implements RouteDAO {

    @Override
    public boolean createRoute(Route r) throws Exception {
        String sql = "INSERT INTO routes (route_id, origin, destination, distance_km, description) "
                   + "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, r.getRouteId());
            pst.setString(2, r.getOrigin());
            pst.setString(3, r.getDestination());
            pst.setInt(4, r.getDistanceKm());
            pst.setString(5, r.getDescription());

            return pst.executeUpdate() > 0;

        } catch (SQLException ex) {
            LoggerUtil.getLogger().severe("createRoute error: " + ex.getMessage());
            throw ex;
        }
    }

    @Override
    public List<Route> getAllRoutes() throws Exception {
        List<Route> list = new ArrayList<>();
        String sql = "SELECT route_id, origin, destination, distance_km FROM routes";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                list.add(new Route(
                        rs.getString("route_id"),
                        rs.getString("origin"),
                        rs.getString("destination"),
                        rs.getInt("distance_km")
                ));
            }
        }

        return list;
    }

    @Override
    public Route getRouteById(String routeId) throws Exception {
        String sql = "SELECT * FROM routes WHERE route_id=?";

        try (Connection conn = DBConnection.getInstance().getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {

            pst.setString(1, routeId);
            ResultSet rs = pst.executeQuery();

            if (rs.next()) {
                return new Route(
                    rs.getString("route_id"),
                    rs.getString("origin"),
                    rs.getString("destination"),
                    rs.getInt("distance_km"),
                    rs.getString("description")
                );
            }
            return null;

        }
    }
}
