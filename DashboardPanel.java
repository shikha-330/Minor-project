package app;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
public class DashboardPanel extends JPanel {

    private JTable tblAll, tblAvailable, tblCart;
    private DefaultTableModel modelAll, modelAvail, modelCart;
    private Connection con;
    private String username;

    public DashboardPanel(String username) {
        this.username = username;
        con = DBConnection.getConnection();

        setLayout(new GridLayout(1, 3, 10, 10));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        modelAll = new DefaultTableModel(new Object[]{"Product Name"}, 0);
        modelAvail = new DefaultTableModel(new Object[]{"Available Product"}, 0);
        modelCart = new DefaultTableModel(new Object[]{"My Cart Items"}, 0);

        tblAll = new JTable(modelAll);
        tblAvailable = new JTable(modelAvail);
        tblCart = new JTable(modelCart);

        add(makeTablePanel("All Products", tblAll));
        add(makeTablePanel("Available Products", tblAvailable));
        add(makeTablePanel("My Cart", tblCart));

        loadData();
    }

    private JPanel makeTablePanel(String title, JTable table) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createTitledBorder(title));
        panel.add(new JScrollPane(table), BorderLayout.CENTER);
        return panel;
    }

    private void loadData() {
        try {
            // Total products
            modelAll.setRowCount(0);
            PreparedStatement ps1 = con.prepareStatement("SELECT name FROM products");
            ResultSet rs1 = ps1.executeQuery();
            while (rs1.next()) modelAll.addRow(new Object[]{rs1.getString("name")});

            // Available products
            modelAvail.setRowCount(0);
            PreparedStatement ps2 = con.prepareStatement("SELECT name FROM products WHERE status = 'Available'");
            ResultSet rs2 = ps2.executeQuery();
            while (rs2.next()) modelAvail.addRow(new Object[]{rs2.getString("name")});

            // My Cart
            modelCart.setRowCount(0);
            PreparedStatement ps3 = con.prepareStatement("SELECT name FROM cart WHERE username = ?");
            ps3.setString(1, username);
            ResultSet rs3 = ps3.executeQuery();
            while (rs3.next()) modelCart.addRow(new Object[]{rs3.getString("name")});

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading dashboard data: " + e.getMessage());
        }
    }
    public void reload() {
    loadData();
}

    // 🔥 THIS FIXES YOUR PROBLEM
    public void refreshDashboard() {
        loadData();
    }
}