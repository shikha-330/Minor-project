package app;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ShopkeeperPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private Connection conn;
    private String username;

    public ShopkeeperPanel(String username) {
        this.username = username;
        conn = DBConnection.getConnection();

        setLayout(new BorderLayout(10, 10));
        setBackground(Color.WHITE);

        JLabel lbl = new JLabel("Customer Orders", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        add(lbl, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Order ID", "Customer", "Product", "Qty", "Amount", "Status", "Date"}, 0
        );

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JButton btnRefresh = new JButton("Refresh Orders");
        JButton btnDelivered = new JButton("Mark Delivered");

        JPanel bottom = new JPanel();
        bottom.add(btnRefresh);
        bottom.add(btnDelivered);

        add(bottom, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadOrders());
        btnDelivered.addActionListener(e -> markDelivered());

        loadOrders();
    }

    private void loadOrders() {
    model.setRowCount(0);

    Connection conn = null;
    PreparedStatement ps = null;
    ResultSet rs = null;

    try {
        conn = DBConnection.getConnection(); // ✔ new connection every time

        String sql = "SELECT id, user_name, product_name, quantity, total_amount, status, order_date " +
                     "FROM shopkeeper_orders ORDER BY order_date DESC";

        ps = conn.prepareStatement(sql);
        rs = ps.executeQuery();

        while (rs.next()) {
            model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("user_name"),
                    rs.getString("product_name"),
                    rs.getInt("quantity"),
                    rs.getDouble("total_amount"),
                    rs.getString("status"),
                    rs.getTimestamp("order_date")
            });
        }

    } catch (Exception ex) {
        ex.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error loading orders");
    } finally {
        try { if (rs != null) rs.close(); } catch (Exception ignore) {}
        try { if (ps != null) ps.close(); } catch (Exception ignore) {}
        try { if (conn != null) conn.close(); } catch (Exception ignore) {}
    }
}

   private void markDelivered() {
    int row = table.getSelectedRow();
    if (row == -1) {
        JOptionPane.showMessageDialog(this, "Select an order!");
        return;
    }

    int orderId = (int) model.getValueAt(row, 0);

    Connection conn = null;
    PreparedStatement ps = null;

    try {
        conn = DBConnection.getConnection(); // ✔ new connection

        ps = conn.prepareStatement("UPDATE shopkeeper_orders SET status='Delivered' WHERE id=?");
        ps.setInt(1, orderId);
        ps.executeUpdate();

        JOptionPane.showMessageDialog(this, "Order marked as delivered!");
        loadOrders();

    } catch (Exception ex) {
        ex.printStackTrace();
    } finally {
        try { if (ps != null) ps.close(); } catch (Exception ignore) {}
        try { if (conn != null) conn.close(); } catch (Exception ignore) {}
    }
}
}