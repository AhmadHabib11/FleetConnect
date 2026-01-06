package observer;

import java.util.ArrayList;
import java.util.List;

public class ShipmentStatusSubject implements Subject {
    
    private static ShipmentStatusSubject instance;
    private List<Observer> observers;
    
    private ShipmentStatusSubject() {
        this.observers = new ArrayList<>();
    }
    
    // Singleton pattern to ensure one subject across the application
    public static synchronized ShipmentStatusSubject getInstance() {
        if (instance == null) {
            instance = new ShipmentStatusSubject();
        }
        return instance;
    }
    
    @Override
    public void attach(Observer observer) {
        if (!observers.contains(observer)) {
            observers.add(observer);
            System.out.println("Observer attached: " + observer.getClass().getSimpleName());
        }
    }
    
    @Override
    public void detach(Observer observer) {
        observers.remove(observer);
        System.out.println("Observer detached: " + observer.getClass().getSimpleName());
    }
    
    @Override
    public void notifyObservers(String message) {
        System.out.println("Notifying " + observers.size() + " observers...");
        for (Observer observer : observers) {
            observer.update(message);
        }
    }
    
    // Method to notify about shipment status change
    public void notifyStatusChange(int shipmentId, String oldStatus, String newStatus, String driverName) {
        String message = String.format(
            "Shipment #%d status updated by %s: %s → %s",
            shipmentId, driverName, oldStatus, newStatus
        );
        notifyObservers(message);
    }
}