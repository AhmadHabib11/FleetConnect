package observer;

import util.LoggerUtil;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class AdminNotificationObserver implements Observer {
    
    private String adminName;
    private List<String> notifications;
    private static final int MAX_NOTIFICATIONS = 100;
    
    public AdminNotificationObserver(String adminName) {
        this.adminName = adminName;
        this.notifications = new ArrayList<>();
    }
    
    @Override
    public void update(String message) {
        String timestamp = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        );
        
        String notification = String.format("[%s] %s", timestamp, message);
        
        // Add to notifications list (keep only last MAX_NOTIFICATIONS)
        notifications.add(0, notification);
        if (notifications.size() > MAX_NOTIFICATIONS) {
            notifications.remove(MAX_NOTIFICATIONS);
        }
        
        // Log the notification
        LoggerUtil.getLogger().info("Admin " + adminName + " notified: " + message);
        
        // Print to console for debugging
        System.out.println("ADMIN NOTIFICATION: " + notification);
    }
    
    public List<String> getNotifications() {
        return new ArrayList<>(notifications);
    }
    
    public String getAdminName() {
        return adminName;
    }
    
    public void clearNotifications() {
        notifications.clear();
    }
    
    public int getNotificationCount() {
        return notifications.size();
    }
}