package model;

public class Route {
    private String routeId;
    private String origin;
    private String destination;
    private int distanceKm;
    private String description;

    public Route(String routeId, String origin, String destination, int distanceKm, String description) {
        this.routeId = routeId;
        this.origin = origin;
        this.destination = destination;
        this.distanceKm = distanceKm;
        this.description = description;
    }

    // Constructor for listing
    public Route(String routeId, String origin, String destination, int distanceKm) {
        this(routeId, origin, destination, distanceKm, null);
    }

    public String getRouteId() { return routeId; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public int getDistanceKm() { return distanceKm; }
    public String getDescription() { return description; }

    public void setRouteId(String routeId) { this.routeId = routeId; }
    public void setOrigin(String origin) { this.origin = origin; }
    public void setDestination(String destination) { this.destination = destination; }
    public void setDistanceKm(int distanceKm) { this.distanceKm = distanceKm; }
    public void setDescription(String description) { this.description = description; }

    public String toString() {
        return routeId + " | " + origin + " → " + destination;
    }
}
