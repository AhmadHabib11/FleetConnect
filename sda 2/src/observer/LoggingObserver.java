package observer;

import util.LoggerUtil;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class LoggingObserver implements Observer {
    
    private String logFilePath;
    
    public LoggingObserver(String logFilePath) {
        this.logFilePath = logFilePath;
    }
    
    @Override
    public void update(String message) {
        String timestamp = LocalDateTime.now().format(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        );
        
        String logEntry = String.format("[%s] %s%n", timestamp, message);
        
        // Write to log file
        try (FileWriter fw = new FileWriter(logFilePath, true);
             PrintWriter pw = new PrintWriter(fw)) {
            pw.print(logEntry);
        } catch (IOException e) {
            LoggerUtil.getLogger().warning("Failed to write to log file: " + e.getMessage());
        }
        
        // Also log using LoggerUtil
        LoggerUtil.getLogger().info("Status Change: " + message);
    }
}