package application;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import controller.ShipmentController;
import controller.DriverController;

import dao.ShipmentDAO;
import dao.ShipmentDAOImpl;
import dao.DriverDAO;
import dao.DriverDAOImpl;
import dao.VehicleDAO;
import dao.VehicleDAOImpl;

import model.Shipment;
import model.Driver;
import model.Vehicle;

import service.ShipmentAllocationService;
import service.ShipmentService;
import service.ShipmentServiceImpl;
import service.AssignmentService;
import service.DriverService;
import service.VehicleService;
import service.UserService;

import util.LoggerUtil;
import util.ValidatorUtil;

import java.util.List;

/* ==============================================================
   MODERN LOGIN SCREEN WITH ROLE SELECTION
   ============================================================== */
class LoginFrame extends JFrame {
    
    // Color palette from your logo
    private static final Color NAVY = new Color(20, 52, 73);
    private static final Color TEAL = new Color(0, 91, 127);
    private static final Color LIME = new Color(166, 206, 57);
    private static final Color PINK = new Color(232, 49, 110);
    private static final Color YELLOW = new Color(255, 198, 41);
    private static final Color LIGHT_BG = new Color(245, 247, 250);
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT_DARK = new Color(33, 37, 41);
    private static final Color TEXT_LIGHT = new Color(108, 117, 125);

    private JTextField tfUser;
    private JPasswordField tfPass;
    private JRadioButton rbAdmin;
    private JRadioButton rbDriver;

    public LoginFrame() {
        setTitle("TranspoLogic - Login");
        setSize(500, 800);
        setMinimumSize(new Dimension(450, 700));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(true);

        // Main container with custom background
        JPanel main = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                     RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Gradient background
                GradientPaint gradient = new GradientPaint(
                    0, 0, NAVY,
                    0, getHeight(), TEAL
                );
                g2d.setPaint(gradient);
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // Decorative circles
                g2d.setColor(new Color(LIME.getRed(), LIME.getGreen(), 
                                       LIME.getBlue(), 30));
                g2d.fillOval(-50, -50, 200, 200);
                
                g2d.setColor(new Color(PINK.getRed(), PINK.getGreen(), 
                                       PINK.getBlue(), 30));
                g2d.fillOval(getWidth() - 150, getHeight() - 150, 200, 200);
            }
        };
        main.setLayout(new GridBagLayout());

        // Login card panel
        JPanel card = createLoginCard();
        
        main.add(card);
        add(main);
    }

    private JPanel createLoginCard() {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                     RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Rounded rectangle background
                g2d.setColor(WHITE);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), 
                                                     getHeight(), 20, 20));
            }
        };
        
        card.setLayout(new BorderLayout(0, 20));
        card.setOpaque(false);
        card.setBorder(new EmptyBorder(40, 40, 40, 40));
        card.setPreferredSize(new Dimension(420, 680));
        card.setMaximumSize(new Dimension(520, 850));

        // Logo section
        JPanel logoPanel = createLogoPanel();
        card.add(logoPanel, BorderLayout.NORTH);

        // Form section
        JPanel formPanel = createFormPanel();
        card.add(formPanel, BorderLayout.CENTER);

        // Button section
        JPanel buttonPanel = createButtonPanel();
        card.add(buttonPanel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createLogoPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        // Logo placeholder
        JLabel logoIcon = new JLabel("🚛") {
            @Override
            public Dimension getPreferredSize() {
                return new Dimension(80, 80);
            }
        };
        logoIcon.setFont(new Font("SansSerif", Font.PLAIN, 60));
        logoIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel title = new JLabel("TRANSPOLOGIC");
        title.setFont(new Font("SansSerif", Font.BOLD, 28));
        title.setForeground(NAVY);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel subtitle = new JLabel("Fleet Management System");
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(TEXT_LIGHT);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        panel.add(logoIcon);
        panel.add(Box.createVerticalStrut(15));
        panel.add(title);
        panel.add(Box.createVerticalStrut(5));
        panel.add(subtitle);
        panel.add(Box.createVerticalStrut(30));

        return panel;
    }

    private JPanel createFormPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        // Role selection
        JLabel lblRole = new JLabel("Login As");
        lblRole.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblRole.setForeground(TEXT_DARK);
        lblRole.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel rolePanel = new JPanel();
        rolePanel.setLayout(new BoxLayout(rolePanel, BoxLayout.X_AXIS));
        rolePanel.setOpaque(false);
        rolePanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        rbAdmin = new JRadioButton("Admin");
        rbAdmin.setFont(new Font("SansSerif", Font.PLAIN, 13));
        rbAdmin.setForeground(TEXT_DARK);
        rbAdmin.setOpaque(false);
        rbAdmin.setFocusPainted(false);
        rbAdmin.setSelected(true);

        rbDriver = new JRadioButton("Driver");
        rbDriver.setFont(new Font("SansSerif", Font.PLAIN, 13));
        rbDriver.setForeground(TEXT_DARK);
        rbDriver.setOpaque(false);
        rbDriver.setFocusPainted(false);

        ButtonGroup roleGroup = new ButtonGroup();
        roleGroup.add(rbAdmin);
        roleGroup.add(rbDriver);

        rolePanel.add(rbAdmin);
        rolePanel.add(Box.createHorizontalStrut(20));
        rolePanel.add(rbDriver);

        // Username field
        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblUser.setForeground(TEXT_DARK);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfUser = createStyledTextField("Enter your username");
        tfUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Password field
        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 13));
        lblPass.setForeground(TEXT_DARK);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        tfPass = createStyledPasswordField("Enter your password");
        tfPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        // Remember me checkbox
        JCheckBox cbRemember = new JCheckBox("Remember me");
        cbRemember.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cbRemember.setForeground(TEXT_LIGHT);
        cbRemember.setOpaque(false);
        cbRemember.setAlignmentX(Component.LEFT_ALIGNMENT);
        cbRemember.setFocusPainted(false);

        panel.add(lblRole);
        panel.add(Box.createVerticalStrut(8));
        panel.add(rolePanel);
        panel.add(Box.createVerticalStrut(20));
        panel.add(lblUser);
        panel.add(Box.createVerticalStrut(8));
        panel.add(tfUser);
        panel.add(Box.createVerticalStrut(20));
        panel.add(lblPass);
        panel.add(Box.createVerticalStrut(8));
        panel.add(tfPass);
        panel.add(Box.createVerticalStrut(12));
        panel.add(cbRemember);

        return panel;
    }

    private JTextField createStyledTextField(String placeholder) {
        JTextField field = new JTextField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                     RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(LIGHT_BG);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), 
                                                     getHeight(), 10, 10));
                
                super.paintComponent(g);
            }
        };
        
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(new EmptyBorder(14, 15, 14, 15));
        field.setOpaque(false);
        field.setForeground(TEXT_DARK);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        field.setPreferredSize(new Dimension(300, 50));
        
        return field;
    }

    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField field = new JPasswordField() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                     RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2d.setColor(LIGHT_BG);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), 
                                                     getHeight(), 10, 10));
                
                super.paintComponent(g);
            }
        };
        
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setBorder(new EmptyBorder(14, 15, 14, 15));
        field.setOpaque(false);
        field.setForeground(TEXT_DARK);
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        field.setPreferredSize(new Dimension(300, 50));
        
        return field;
    }

    private JPanel createButtonPanel() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setOpaque(false);

        // Login button
        JButton btnLogin = new JButton("Login") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                     RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2d.setColor(NAVY);
                } else if (getModel().isRollover()) {
                    GradientPaint gradient = new GradientPaint(
                        0, 0, TEAL,
                        0, getHeight(), NAVY
                    );
                    g2d.setPaint(gradient);
                } else {
                    GradientPaint gradient = new GradientPaint(
                        0, 0, LIME,
                        getWidth(), 0, new Color(146, 186, 47)
                    );
                    g2d.setPaint(gradient);
                }
                
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), 
                                                     getHeight(), 10, 10));
                
                g2d.setColor(WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x, y);
            }
        };
        
        btnLogin.setFont(new Font("SansSerif", Font.BOLD, 16));
        btnLogin.setForeground(WHITE);
        btnLogin.setContentAreaFilled(false);
        btnLogin.setBorderPainted(false);
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogin.setPreferredSize(new Dimension(300, 50));
        btnLogin.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        btnLogin.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLogin.addActionListener(e -> handleLogin());

        // Forgot password link
        JLabel lblForgot = new JLabel("Forgot password?");
        lblForgot.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblForgot.setForeground(TEAL);
        lblForgot.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblForgot.setCursor(new Cursor(Cursor.HAND_CURSOR));

        panel.add(Box.createVerticalStrut(20));
        panel.add(btnLogin);
        panel.add(Box.createVerticalStrut(15));
        panel.add(lblForgot);

        return panel;
    }

    private void handleLogin() {
        String username = tfUser.getText().trim();
        String password = new String(tfPass.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Please enter both username and password", 
                "Login Error", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (rbAdmin.isSelected()) {
            // Admin login
            UserService userService = new UserService();
            boolean loggedIn = userService.login(username, password);
            
            if (loggedIn) {
                new DashboardFrame().setVisible(true);
                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Invalid admin credentials", 
                    "Login Failed", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } else {
            // Driver login - just open the screen for now
            new DriverShipmentsFrame(username).setVisible(true);
            this.dispose();
        }
    }
}

/* ==============================================================
   DRIVER SHIPMENTS SCREEN
   ============================================================== */
class DriverShipmentsFrame extends JFrame {
    
    private static final Color NAVY = new Color(20, 52, 73);
    private static final Color TEAL = new Color(0, 91, 127);
    private static final Color LIME = new Color(166, 206, 57);
    private static final Color PINK = new Color(232, 49, 110);
    private static final Color WHITE = Color.WHITE;
    private static final Color LIGHT_BG = new Color(245, 247, 250);
    private static final Color TEXT_DARK = new Color(33, 37, 41);
    
    private String driverUsername;
    private String driverName;
    private JTable shipmentsTable;
    private DefaultTableModel tableModel;
    private JLabel statsLabel;
    
    public DriverShipmentsFrame(String username) {
        this.driverUsername = username;
        
        // Map username to driver name from database
        if (!loadDriverInfo()) {
            JOptionPane.showMessageDialog(this, 
                "Driver not found in database!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            dispose();
            new LoginFrame().setVisible(true);
            return;
        }
        
        setTitle("TranspoLogic - My Shipments");
        setSize(1200, 750);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        initComponents();
        loadDriverShipments();
    }
    
    private boolean loadDriverInfo() {
        try {
            DriverDAO driverDAO = new DriverDAOImpl();
            Driver driver = driverDAO.getDriverByName(driverUsername);
            
            if (driver != null) {
                this.driverName = driver.getName();
                return true;
            }
            return false;
            
        } catch (Exception e) {
            LoggerUtil.getLogger().severe("Error loading driver info: " + e.getMessage());
            e.printStackTrace();
            return false;
        }
    }
    
    private void initComponents() {
        setLayout(new BorderLayout(0, 0));
        
        // Header panel
        JPanel headerPanel = createHeaderPanel();
        add(headerPanel, BorderLayout.NORTH);
        
        // Main content panel
        JPanel contentPanel = createContentPanel();
        add(contentPanel, BorderLayout.CENTER);
    }
    
    private JPanel createHeaderPanel() {
        JPanel panel = new JPanel() {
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
        panel.setLayout(new BorderLayout());
        panel.setPreferredSize(new Dimension(getWidth(), 100));
        panel.setBorder(new EmptyBorder(20, 30, 20, 30));
        
        // Title section
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        
        JLabel titleLabel = new JLabel("My Shipments");
        titleLabel.setFont(new Font("SansSerif", Font.BOLD, 28));
        titleLabel.setForeground(WHITE);
        
        JLabel subtitleLabel = new JLabel("Driver: " + driverName);
        subtitleLabel.setFont(new Font("SansSerif", Font.PLAIN, 15));
        subtitleLabel.setForeground(new Color(255, 255, 255, 220));
        
        statsLabel = new JLabel("Loading shipments...");
        statsLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        statsLabel.setForeground(LIME);
        
        titlePanel.add(titleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitleLabel);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(statsLabel);
        
        // Logout button
        JButton btnLogout = createStyledButton("Logout", PINK);
        btnLogout.addActionListener(e -> logout());
        
        panel.add(titlePanel, BorderLayout.WEST);
        panel.add(btnLogout, BorderLayout.EAST);
        
        return panel;
    }
    
    private JPanel createContentPanel() {
        JPanel panel = new JPanel(new BorderLayout(20, 20));
        panel.setBackground(LIGHT_BG);
        panel.setBorder(new EmptyBorder(30, 30, 30, 30));
        
        // Table
        String[] columns = {"Shipment ID", "Cargo Type", "Weight (kg)", 
                           "Pickup Point", "Destination", "Status", "Vehicle No"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        
        shipmentsTable = new JTable(tableModel);
        shipmentsTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        shipmentsTable.setRowHeight(40);
        shipmentsTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        shipmentsTable.getTableHeader().setBackground(NAVY);
        shipmentsTable.getTableHeader().setForeground(WHITE);
        shipmentsTable.getTableHeader().setPreferredSize(new Dimension(0, 45));
        shipmentsTable.setSelectionBackground(new Color(166, 206, 57, 100));
        shipmentsTable.setGridColor(new Color(220, 220, 220));
        
        JScrollPane scrollPane = new JScrollPane(shipmentsTable);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(WHITE);
        
        // Buttons panel
        JPanel buttonsPanel = new JPanel();
        buttonsPanel.setOpaque(false);
        buttonsPanel.setLayout(new BoxLayout(buttonsPanel, BoxLayout.X_AXIS));
        
        JButton btnRefresh = createStyledButton("🔄 Refresh", TEAL);
        btnRefresh.addActionListener(e -> loadDriverShipments());
        
        JButton btnUpdateStatus = createStyledButton("✓ Update Status", LIME);
        btnUpdateStatus.addActionListener(e -> updateShipmentStatus());
        
        JButton btnViewDetails = createStyledButton("📋 View Details", NAVY);
        btnViewDetails.addActionListener(e -> viewShipmentDetails());
        
        buttonsPanel.add(btnRefresh);
        buttonsPanel.add(Box.createHorizontalStrut(10));
        buttonsPanel.add(btnUpdateStatus);
        buttonsPanel.add(Box.createHorizontalStrut(10));
        buttonsPanel.add(btnViewDetails);
        buttonsPanel.add(Box.createHorizontalGlue());
        
        panel.add(scrollPane, BorderLayout.CENTER);
        panel.add(buttonsPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, 
                                     RenderingHints.VALUE_ANTIALIAS_ON);
                
                Color btnColor = color;
                if (getModel().isPressed()) {
                    btnColor = btnColor.darker().darker();
                } else if (getModel().isRollover()) {
                    btnColor = btnColor.darker();
                }
                
                g2d.setColor(btnColor);
                g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), 
                                                     getHeight(), 10, 10));
                
                g2d.setColor(WHITE);
                g2d.setFont(getFont());
                FontMetrics fm = g2d.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
                g2d.drawString(getText(), x, y);
            }
        };
        
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setForeground(WHITE);
        button.setContentAreaFilled(false);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(150, 45));
        
        return button;
    }
    
    private void loadDriverShipments() {
        try {
            ShipmentDAO shipmentDAO = new ShipmentDAOImpl();
            List<Shipment> shipments = shipmentDAO.getShipmentsByDriver(driverName);
            
            tableModel.setRowCount(0);
            
            int pendingCount = 0;
            int inTransitCount = 0;
            int deliveredCount = 0;
            
            for (Shipment s : shipments) {
                tableModel.addRow(new Object[]{
                    s.getId(),
                    s.getCargoType(),
                    s.getWeight(),
                    s.getPickupPoint(),
                    s.getDestination(),
                    s.getStatus(),
                    s.getVehicleNo() != null ? s.getVehicleNo() : "Not Assigned"
                });
                
                // Count statuses
                String status = s.getStatus();
                if ("Pending".equalsIgnoreCase(status)) pendingCount++;
                else if ("In Transit".equalsIgnoreCase(status)) inTransitCount++;
                else if ("Delivered".equalsIgnoreCase(status)) deliveredCount++;
            }
            
            // Update stats label
            statsLabel.setText(String.format("Total: %d | Pending: %d | In Transit: %d | Delivered: %d", 
                shipments.size(), pendingCount, inTransitCount, deliveredCount));
            
            if (shipments.isEmpty()) {
                JOptionPane.showMessageDialog(this, 
                    "No shipments assigned to you yet.", 
                    "Info", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
        } catch (Exception e) {
            LoggerUtil.getLogger().severe("Error loading shipments: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Failed to load shipments: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateShipmentStatus() {
        int selectedRow = shipmentsTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a shipment to update", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int shipmentId = (int) tableModel.getValueAt(selectedRow, 0);
        String currentStatus = (String) tableModel.getValueAt(selectedRow, 5);
        
        String[] statuses = {"Pending", "In Transit", "Delivered", "Cancelled"};
        String newStatus = (String) JOptionPane.showInputDialog(
            this,
            "Select new status for Shipment ID: " + shipmentId,
            "Update Status",
            JOptionPane.QUESTION_MESSAGE,
            null,
            statuses,
            currentStatus
        );
        
        if (newStatus != null && !newStatus.equals(currentStatus)) {
            try {
                ShipmentDAO shipmentDAO = new ShipmentDAOImpl();
                boolean updated = shipmentDAO.updateShipmentStatus(shipmentId, newStatus);
                
                if (updated) {
                    JOptionPane.showMessageDialog(this, 
                        "Shipment status updated successfully!", 
                        "Success", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadDriverShipments();
                } else {
                    JOptionPane.showMessageDialog(this, 
                        "Failed to update shipment status", 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (Exception e) {
                LoggerUtil.getLogger().severe("Error updating status: " + e.getMessage());
                JOptionPane.showMessageDialog(this, 
                    "Error: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void viewShipmentDetails() {
        int selectedRow = shipmentsTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Please select a shipment to view details", 
                "No Selection", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int shipmentId = (int) tableModel.getValueAt(selectedRow, 0);
        String cargoType = (String) tableModel.getValueAt(selectedRow, 1);
        int weight = (int) tableModel.getValueAt(selectedRow, 2);
        String pickup = (String) tableModel.getValueAt(selectedRow, 3);
        String destination = (String) tableModel.getValueAt(selectedRow, 4);
        String status = (String) tableModel.getValueAt(selectedRow, 5);
        String vehicleNo = (String) tableModel.getValueAt(selectedRow, 6);
        
        String details = String.format(
            "Shipment Details\n" +
            "================\n\n" +
            "Shipment ID: %d\n" +
            "Cargo Type: %s\n" +
            "Weight: %d kg\n" +
            "Pickup Point: %s\n" +
            "Destination: %s\n" +
            "Status: %s\n" +
            "Vehicle No: %s\n" +
            "Driver: %s",
            shipmentId, cargoType, weight, pickup, destination, status, vehicleNo, driverName
        );
        
        JOptionPane.showMessageDialog(this, 
            details, 
            "Shipment Details", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    private void logout() {
        int choice = JOptionPane.showConfirmDialog(this, 
            "Are you sure you want to logout?", 
            "Confirm Logout", 
            JOptionPane.YES_NO_OPTION);
        
        if (choice == JOptionPane.YES_OPTION) {
            new LoginFrame().setVisible(true);
            this.dispose();
        }
    }
}