package model;

public class DriverPerformance {

    private String driverName;
    private int totalTrips;
    private int onTimeTrips;
    private int delayedTrips;

    public DriverPerformance(String driverName, int totalTrips, int onTimeTrips, int delayedTrips) {
        this.driverName = driverName;
        this.totalTrips = totalTrips;
        this.onTimeTrips = onTimeTrips;
        this.delayedTrips = delayedTrips;
    }

    public String getDriverName() { return driverName; }
    public int getTotalTrips() { return totalTrips; }
    public int getOnTimeTrips() { return onTimeTrips; }
    public int getDelayedTrips() { return delayedTrips; }
}
