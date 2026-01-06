package application;

import observer.AdminNotificationObserver;
import observer.ShipmentStatusSubject;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.util.List;

class AdminNotificationFrame extends JFrame {
    
    private static final Color NAVY = new Color(20, 52, 73);
    private static final Color TEAL = new Color(0, 91, 127);
    private static final Color WHITE = Color.WHITE;
    
    private AdminNotificationPanel notificationPanel;
    
    // FIXED: Accept observer as parameter
    public AdminNotificationFrame(AdminNotificationObserver observer) {
        setTitle("TranspoLogic - Admin Notifications");
        setSize(600, 500);
        setLocationRelativeTo(null);
        
        initComponents(observer);
    }
    
    private void initComponents(AdminNotificationObserver observer) {
        setLayout(new BorderLayout());
        
        // Header
        JPanel headerPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                GradientPaint gradient = new GradientPaint(
                    0, 0, NAVY,
                    getWidth(), 0, TEAL
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setPreferredSize(new Dimension(getWidth(), 60));
        headerPanel.setLayout(new BorderLayout());
        headerPanel.setBorder(new EmptyBorder(15, 20, 15, 20));
        
        JLabel titleLabel = new JLabel("Real-time Notifications");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 20));
        titleLabel.setForeground(WHITE);
        
        headerPanel.add(titleLabel, BorderLayout.WEST);
        
        // FIXED: Pass the observer to the panel
        notificationPanel = new AdminNotificationPanel(observer);
        
        add(headerPanel, BorderLayout.NORTH);
        add(notificationPanel, BorderLayout.CENTER);
        
        // Cleanup on close
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                notificationPanel.cleanup();
            }
        });
    }
}