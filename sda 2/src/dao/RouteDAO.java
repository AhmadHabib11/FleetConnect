package dao;

import model.Route;
import java.util.List;

public interface RouteDAO {
    boolean createRoute(Route r) throws Exception;
    List<Route> getAllRoutes() throws Exception;
    Route getRouteById(String routeId) throws Exception;
}
