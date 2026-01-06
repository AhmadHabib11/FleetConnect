package service;

import model.Route;
import java.util.List;

public interface RouteService {
    boolean createRoute(Route r) throws Exception;
    List<Route> getAllRoutes() throws Exception;
}
