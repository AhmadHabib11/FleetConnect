package observer;

import util.LoggerUtil;

public class EmailNotificationObserver implements Observer {
    
    private String adminEmail;
    
    public EmailNotificationObserver(String adminEmail) {
        this.adminEmail = adminEmail;
    }
    
    @Override
    public void update(String message) {
        // In a real application, this would send an email
        // For now, we'll just log it
        LoggerUtil.getLogger().info(
            String.format("Email notification sent to %s: %s", adminEmail, message)
        );
        
    }
    
    public String getAdminEmail() {
        return adminEmail;
    }
}