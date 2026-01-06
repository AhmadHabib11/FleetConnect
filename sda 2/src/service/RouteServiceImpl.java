package service;

import dao.RouteDAO;
import dao.RouteDAOImpl;
import model.Route;

import java.util.List;

public class RouteServiceImpl implements RouteService {

    RouteDAO dao = new RouteDAOImpl();

    @Override
    public boolean createRoute(Route r) throws Exception {
        return dao.createRoute(r);
    }

    @Override
    public List<Route> getAllRoutes() throws Exception {
        return dao.getAllRoutes();
    }
}
