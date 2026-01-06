package application;

import observer.AdminNotificationObserver;
import observer.ShipmentStatusSubject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

public class AdminNotificationPanel extends JPanel {
    
    private static final Color NAVY = new Color(20, 52, 73);
    private static final Color TEAL = new Color(0, 91, 127);
    private static final Color LIME = new Color(166, 206, 57);
    private static final Color PINK = new Color(232, 49, 110);
    private static final Color WHITE = Color.WHITE;
    private static final Color LIGHT_BG = new Color(245, 247, 250);
    private static final Color TEXT_DARK = new Color(33, 37, 41);
    
    private AdminNotificationObserver observer;
    private JList<String> notificationList;
    private DefaultListModel<String> listModel;
    private JLabel countLabel;
    private JButton clearButton;
    private Timer refreshTimer;
    
    // FIXED: Accept observer as parameter instead of creating a new one
    public AdminNotificationPanel(AdminNotificationObserver observer) {
        this.observer = observer;
        
        initComponents();
        
        // Start a timer to refresh notifications every 2 seconds
        refreshTimer = new Timer(2000, e -> refreshNotifications());
        refreshTimer.start();
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(10, 10));
        setBackground(LIGHT_BG);
        setBorder(new EmptyBorder(15, 15, 15, 15));
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Notification list
        listModel = new DefaultListModel<>();
        notificationList = new JList<>(listModel);
        notificationList.setFont(new Font("SansSerif", Font.PLAIN, 12));
        notificationList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        notificationList.setCellRenderer(new NotificationCellRenderer());
        notificationList.setBackground(WHITE);
        
        JScrollPane scrollPane = new JScrollPane(notificationList);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        scrollPane.setPreferredSize(new Dimension(400, 300));
        
        add(scrollPane, BorderLayout.CENTER);
        
        // Load initial notifications
        refreshNotifications();
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        
        // Title with icon
        JLabel titleLabel = new JLabel("🔔 Notifications");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 16));
        titleLabel.setForeground(NAVY);
        
        // Count label
        countLabel = new JLabel("0 notifications");
        countLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        countLabel.setForeground(TEXT_DARK);
        
        // Clear button
        clearButton = createStyledButton("Clear All");
        clearButton.addActionListener(e -> clearNotifications());
        
        JPanel leftPanel = new JPanel();
        leftPanel.setOpaque(false);
        leftPanel.setLayout(new BoxLayout(leftPanel, BoxLayout.Y_AXIS));
        leftPanel.add(titleLabel);
        leftPanel.add(Box.createVerticalStrut(5));
        leftPanel.add(countLabel);
        
        panel.add(leftPanel, BorderLayout.WEST);
        panel.add(clearButton, BorderLayout.EAST);
        
        return panel;
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                     RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color btnColor = PINK;
                if (getModel().isPressed()) {
                    btnColor = btnColor.darker().darker();
                } else if (getModel().isRollover()) {
                    btnColor = btnColor.darker();
                }
                
                g2d.setColor(btnColor);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), 
                                                     getHeight(), 8, 8));
                
                g2d.setColor(WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x, y);
            }
        };
        
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(100, 35));
        
        return button;
    }
    
    private void refreshNotifications() {
        List<String> notifications = observer.getNotifications();
        
        SwingUtilities.invokeLater(() -> {
            listModel.clear();
            
            if (notifications.isEmpty()) {
                listModel.addElement("No notifications yet");
            } else {
                for (String notification : notifications) {
                    listModel.addElement(notification);
                }
            }
            
            // Update count
            int count = observer.getNotificationCount();
            countLabel.setText(count + (count == 1 ? " notification" : " notifications"));
        });
    }
    
    private void clearNotifications() {
        int choice = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to clear all notifications?",
            "Clear Notifications",
            JOptionPane.YES_NO_OPTION
        );
        
        if (choice == JOptionPane.YES_OPTION) {
            observer.clearNotifications();
            refreshNotifications();
        }
    }
    
    public void cleanup() {
        // Stop the refresh timer
        if (refreshTimer != null) {
            refreshTimer.stop();
        }
        // Note: Don't detach the observer here since it's managed by DashboardFrame
    }
    
    /**
     * Custom cell renderer for notifications
     */
    private class NotificationCellRenderer extends DefaultListCellRenderer {
        @Override
        public Component getListCellRendererComponent(JList<?> list, Object value, 
                                                     int index, boolean isSelected, 
                                                     boolean cellHasFocus) {
            JLabel label = (JLabel) super.getListCellRendererComponent(
                list, value, index, isSelected, cellHasFocus
            );
            
            label.setBorder(new EmptyBorder(10, 10, 10, 10));
            
            String notification = value.toString();
            
            if (notification.contains("No notifications")) {
                label.setForeground(Color.GRAY);
                label.setFont(new Font("SansSerif", Font.ITALIC, 12));
            } else {
                // Color code based on status
                if (notification.contains("Delivered")) {
                    label.setForeground(new Color(40, 167, 69)); // Green
                } else if (notification.contains("Cancelled")) {
                    label.setForeground(new Color(220, 53, 69)); // Red
                } else if (notification.contains("In Transit")) {
                    label.setForeground(new Color(0, 123, 255)); // Blue
                } else {
                    label.setForeground(TEXT_DARK);
                }
            }
            
            if (isSelected) {
                label.setBackground(new Color(166, 206, 57, 100));
            } else {
                label.setBackground(WHITE);
            }
            
            return label;
        }
    }
}