package application;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.awt.geom.RoundRectangle2D;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;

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
import model.Route;
import model.Vehicle;

import service.ShipmentAllocationService;
import service.ShipmentService;
import service.ShipmentServiceImpl;
import service.AssignmentService;
import service.DriverService;
import service.RouteService;
import service.RouteServiceImpl;
import service.VehicleService;

import util.LoggerUtil;
import util.ValidatorUtil;


class AssignRouteFrame extends JFrame {

 // Color palette (same as Dashboard)
 private static final Color NAVY = new Color(20, 52, 73);
 private static final Color TEAL = new Color(0, 91, 127);
 private static final Color LIME = new Color(166, 206, 57);
 private static final Color PINK = new Color(232, 49, 110);
 private static final Color YELLOW = new Color(255, 198, 41);
 private static final Color LIGHT_BG = new Color(245, 247, 250);
 private static final Color WHITE = Color.WHITE;
 private static final Color TEXT_DARK = new Color(33, 37, 41);
 private static final Color TEXT_LIGHT = new Color(108, 117, 125);

 private JComboBox<String> cbVehicles;
 private JTable tblRoutes;
 private DashboardFrame dashboard;
 private VehicleService vehicleService = new VehicleService();
 private RouteService routeService = new RouteServiceImpl();

 public AssignRouteFrame(DashboardFrame dashboard) {
     this.dashboard = dashboard;

     setTitle("TranspoLogic - Assign Route");
     setSize(900, 750);
     setLocationRelativeTo(null);
     setDefaultCloseOperation(DISPOSE_ON_CLOSE);

     JPanel main = new JPanel(new BorderLayout());
     main.setBackground(LIGHT_BG);

     JPanel topBar = createTopBar();
     JPanel content = createContentPanel();

     main.add(topBar, BorderLayout.NORTH);
     main.add(content, BorderLayout.CENTER);

     add(main);
 }

 /* ==============================================================
    TOP BAR
    ============================================================== */
 private JPanel createTopBar() {
     JPanel bar = new JPanel(new BorderLayout()) {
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

     bar.setPreferredSize(new Dimension(0, 70));
     bar.setBorder(new EmptyBorder(15, 30, 15, 30));

     JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
     left.setOpaque(false);

     JButton btnBack = createTopBarButton("← Back");
     btnBack.addActionListener(e -> goBack());

     JLabel title = new JLabel("Assign Route");
     title.setFont(new Font("SansSerif", Font.BOLD, 24));
     title.setForeground(WHITE);

     left.add(btnBack);
     left.add(title);
     bar.add(left, BorderLayout.WEST);

     return bar;
 }

 private JButton createTopBarButton(String text) {
     JButton btn = new JButton(text) {
         @Override
         protected void paintComponent(Graphics g) {
             Graphics2D g2d = (Graphics2D) g;

             if (getModel().isPressed()) g2d.setColor(new Color(LIME.getRed(), LIME.getGreen(), LIME.getBlue(), 200));
             else if (getModel().isRollover()) g2d.setColor(LIME);
             else g2d.setColor(new Color(255, 255, 255, 30));

             g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 8, 8));

             g2d.setColor(WHITE);
             FontMetrics fm = g2d.getFontMetrics();
             int x = (getWidth() - fm.stringWidth(getText())) / 2;
             int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
             g2d.drawString(getText(), x, y);
         }
     };

     btn.setFont(new Font("SansSerif", Font.BOLD, 13));
     btn.setContentAreaFilled(false);
     btn.setBorderPainted(false);
     btn.setFocusPainted(false);
     btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
     btn.setPreferredSize(new Dimension(120, 40));
     return btn;
 }

 /* ==============================================================
    CONTENT PANEL
    ============================================================== */
 private JPanel createContentPanel() {
     JPanel content = new JPanel(new GridBagLayout());
     content.setBackground(LIGHT_BG);

     JPanel card = createFormCard();

     content.add(card);
     return content;
 }

 private JPanel createFormCard() {
     JPanel card = new JPanel() {
         @Override
         protected void paintComponent(Graphics g) {
             Graphics2D g2d = (Graphics2D) g;

             g2d.setColor(WHITE);
             g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 20, 20));

             GradientPaint gradient = new GradientPaint(
                     0, 0, YELLOW,
                     getWidth(), 0, new Color(225, 178, 20)
             );
             g2d.setPaint(gradient);
             g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), 5, 20, 20));
         }
     };

     card.setOpaque(false);
     card.setLayout(new BorderLayout(0, 25));
     card.setBorder(new EmptyBorder(40, 40, 40, 40));
     card.setPreferredSize(new Dimension(700, 580));

     card.add(createHeaderPanel(), BorderLayout.NORTH);
     card.add(createFormPanel(), BorderLayout.CENTER);
     card.add(createButtonPanel(), BorderLayout.SOUTH);

     return card;
 }

 /* ==============================================================
    CARD HEADER
    ============================================================== */
 private JPanel createHeaderPanel() {
     JPanel panel = new JPanel();
     panel.setOpaque(false);
     panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

     JLabel icon = new JLabel("🗺️", SwingConstants.CENTER);
     icon.setFont(new Font("SansSerif", Font.PLAIN, 50));
     icon.setAlignmentX(Component.CENTER_ALIGNMENT);

     JLabel title = new JLabel("Assign Route to Vehicle");
     title.setFont(new Font("SansSerif", Font.BOLD, 24));
     title.setForeground(NAVY);
     title.setAlignmentX(Component.CENTER_ALIGNMENT);

     JLabel subtitle = new JLabel("Select a vehicle and choose a delivery route");
     subtitle.setFont(new Font("SansSerif", Font.PLAIN, 13));
     subtitle.setForeground(TEXT_LIGHT);
     subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

     panel.add(icon);
     panel.add(Box.createVerticalStrut(15));
     panel.add(title);
     panel.add(Box.createVerticalStrut(5));
     panel.add(subtitle);

     return panel;
 }

 /* ==============================================================
    FORM PANEL
    ============================================================== */
 private JPanel createFormPanel() {
     JPanel panel = new JPanel(new BorderLayout(0, 20));
     panel.setOpaque(false);

     // Vehicle dropdown
     JPanel vehiclePanel = new JPanel();
     vehiclePanel.setOpaque(false);
     vehiclePanel.setLayout(new BoxLayout(vehiclePanel, BoxLayout.Y_AXIS));

     JLabel lblVehicle = new JLabel("Select Vehicle *");
     lblVehicle.setFont(new Font("SansSerif", Font.BOLD, 14));
     lblVehicle.setForeground(TEXT_DARK);
     lblVehicle.setAlignmentX(Component.LEFT_ALIGNMENT);

     cbVehicles = new JComboBox<>();
     cbVehicles.setFont(new Font("SansSerif", Font.PLAIN, 14));
     cbVehicles.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

     loadVehiclesFromDB();
     cbVehicles.setFont(new Font("SansSerif", Font.PLAIN, 14));
     cbVehicles.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

     vehiclePanel.add(lblVehicle);
     vehiclePanel.add(Box.createVerticalStrut(8));
     vehiclePanel.add(cbVehicles);

     // Table of available routes
     String[] cols = {"Route ID", "Origin", "Destination", "Distance (km)"};
     Object[][] data = loadRoutesFromDB();

     tblRoutes = new JTable(data, cols);
     tblRoutes.setRowHeight(28);
     tblRoutes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

     JScrollPane scroll = new JScrollPane(tblRoutes);
     scroll.setBorder(BorderFactory.createEmptyBorder());

     panel.add(vehiclePanel, BorderLayout.NORTH);
     panel.add(scroll, BorderLayout.CENTER);

     return panel;
 }
 
 
 private void loadVehiclesFromDB() {
	    try {
	        for (Vehicle v : vehicleService.getAvailableVehicles()) {
	            cbVehicles.addItem(v.getRegistrationNumber() + " | " + v.getModel());
	        }
	    } catch (Exception e) {
	        JOptionPane.showMessageDialog(this, "Failed to load vehicles.");
	    }
}
 
 private Object[][] loadRoutesFromDB() {
	    try {
	        var list = routeService.getAllRoutes();
	        Object[][] rows = new Object[list.size()][4];

	        for (int i = 0; i < list.size(); i++) {
	            var r = list.get(i);
	            rows[i][0] = r.getRouteId();
	            rows[i][1] = r.getOrigin();
	            rows[i][2] = r.getDestination();
	            rows[i][3] = r.getDistanceKm();
	        }
	        return rows;

	    } catch (Exception e) {
	        JOptionPane.showMessageDialog(this, "Failed to load routes.");
	        return new Object[0][4];
	    }
}



 /* ==============================================================
    BUTTON PANEL
    ============================================================== */
 private JPanel createButtonPanel() {
     JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
     panel.setOpaque(false);

     JButton btnAssign = createPrimaryButton("Assign Route");
     btnAssign.addActionListener(e -> assignRoute());

     JButton btnSave = createPrimaryButton("Save");
     btnSave.addActionListener(e -> saveRoute());

     JButton btnCancel = createSecondaryButton("Cancel");
     btnCancel.addActionListener(e -> goBack());

     panel.add(btnAssign);
     panel.add(btnSave);
     panel.add(btnCancel);

     return panel;
 }

 private JButton createPrimaryButton(String text) {
     JButton btn = new JButton(text) {
         @Override
         protected void paintComponent(Graphics g) {
             Graphics2D g2d = (Graphics2D) g;

             if (getModel().isPressed()) g2d.setColor(new Color(200, 170, 20));
             else if (getModel().isRollover()) {
                 GradientPaint gp = new GradientPaint(0, 0, YELLOW, getWidth(), 0, new Color(225, 178, 20));
                 g2d.setPaint(gp);
             } else {
                 GradientPaint gp = new GradientPaint(0, 0, new Color(225, 178, 20), getWidth(), 0, YELLOW);
                 g2d.setPaint(gp);
             }

             g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));

             g2d.setColor(WHITE);
             FontMetrics fm = g2d.getFontMetrics();
             int x = (getWidth() - fm.stringWidth(getText())) / 2;
             int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
             g2d.drawString(getText(), x, y);
         }
     };

     btn.setFont(new Font("SansSerif", Font.BOLD, 15));
     btn.setContentAreaFilled(false);
     btn.setBorderPainted(false);
     btn.setFocusPainted(false);
     btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
     btn.setPreferredSize(new Dimension(200, 50));
     return btn;
 }

 private JButton createSecondaryButton(String text) {
     JButton btn = new JButton(text) {
         @Override
         protected void paintComponent(Graphics g) {
             Graphics2D g2d = (Graphics2D) g;

             g2d.setColor(LIGHT_BG);
             g2d.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));

             g2d.setColor(TEXT_DARK);
             g2d.setStroke(new BasicStroke(2));
             g2d.draw(new RoundRectangle2D.Float(1, 1, getWidth() - 2, getHeight() - 2, 10, 10));

             FontMetrics fm = g2d.getFontMetrics();
             int x = (getWidth() - fm.stringWidth(getText())) / 2;
             int y = ((getHeight() - fm.getHeight()) / 2) + fm.getAscent();
             g2d.drawString(getText(), x, y);
         }
     };

     btn.setFont(new Font("SansSerif", Font.BOLD, 15));
     btn.setContentAreaFilled(false);
     btn.setBorderPainted(false);
     btn.setFocusPainted(false);
     btn.setPreferredSize(new Dimension(150, 50));
     return btn;
 }

 /* ==============================================================
    LOGIC – ASSIGN ROUTE
    ============================================================== */
 private void assignRoute() {
	    int selectedRow = tblRoutes.getSelectedRow();
	    if (selectedRow == -1) {
	        JOptionPane.showMessageDialog(this, "Please select a route.", "Error", JOptionPane.WARNING_MESSAGE);
	        return;
	    }

	    String vehicleItem = cbVehicles.getSelectedItem().toString();
	    String vehicleNo = vehicleItem.split("\\|")[0].trim();

	    String routeId = tblRoutes.getValueAt(selectedRow, 0).toString();
	    String routeName = tblRoutes.getValueAt(selectedRow, 1).toString()
	            + " → "
	            + tblRoutes.getValueAt(selectedRow, 2).toString();

	    boolean success = vehicleService.assignRoute(vehicleNo, routeId, routeName);

	    if (success) {
	        JOptionPane.showMessageDialog(this,
	                "Route assigned successfully!\n\nVehicle: "
	                        + vehicleNo + "\nRoute: " + routeId);
	    } else {
	        JOptionPane.showMessageDialog(this, "Failed to assign route.");
	    }
	}


 private void saveRoute() {
	    String id = JOptionPane.showInputDialog("Enter Route ID:");
	    String origin = JOptionPane.showInputDialog("Enter Origin:");
	    String dest = JOptionPane.showInputDialog("Enter Destination:");
	    String distStr = JOptionPane.showInputDialog("Enter Distance (km):");

	    if (id == null || origin == null || dest == null || distStr == null)
	        return;

	    int dist;
	    try {
	        dist = Integer.parseInt(distStr);
	    } catch (Exception e) {
	        JOptionPane.showMessageDialog(this, "Distance must be a number.");
	        return;
	    }

	    Route r = new Route(id, origin, dest, dist, null);

	    try {
	        boolean ok = routeService.createRoute(r);
	        if (ok) {
	            JOptionPane.showMessageDialog(this, "Route added!");
	            reloadRoutesTable();
	        } else {
	            JOptionPane.showMessageDialog(this, "Unable to add route.");
	        }
	    } catch (Exception e) {
	        JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
	    }
	}

 private void reloadRoutesTable() {
	    Object[][] data = loadRoutesFromDB();
	    String[] cols = {"Route ID", "Origin", "Destination", "Distance (km)"};

	    tblRoutes.setModel(new javax.swing.table.DefaultTableModel(data, cols));
	}


 /* ==============================================================
    NAVIGATION
    ============================================================== */
 private void goBack() {
     dashboard.setVisible(true);
     this.dispose();
 }
}