package app;

import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import java.sql.*;

public class CartPanel extends JPanel {

    private JTable cartTable;
    private DefaultTableModel model;
    private JButton btnCheckout;
    private Connection conn;
    private String username;
    @SuppressWarnings("unused")
    private MainWindow window;

    public CartPanel(MainWindow window, String username) {
        this.username = username;
        this.window = window;
        this.conn = DBConnection.getConnection();

        setLayout(new BorderLayout());
        setBackground(new Color(245, 245, 245));

        JLabel lblTitle = new JLabel("🛒 My Cart", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(lblTitle, BorderLayout.NORTH);

        model = new DefaultTableModel(new Object[]{"Product", "Qty", "Price", "Total"}, 0);
        cartTable = new JTable(model);
        add(new JScrollPane(cartTable), BorderLayout.CENTER);

        btnCheckout = new JButton("Checkout");
        JPanel bottom = new JPanel();
        bottom.add(btnCheckout);
        add(bottom, BorderLayout.SOUTH);

        loadCartItems();  // initial load

        btnCheckout.addActionListener(e -> {
            int totalItems = model.getRowCount();
            if (totalItems == 0) {
                JOptionPane.showMessageDialog(this, "Cart is empty!");
                return;
            }

            double total = 0;
            for (int i = 0; i < model.getRowCount(); i++) {
                total += (double) model.getValueAt(i, 3);
            }

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Proceed to checkout and pay ₹" + total + "?",
                    "Confirm",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                PaymentPanel payPanel = window.getPaymentPanel();
                payPanel.setAmount(total);
                window.showPanel("Payment");
            }
        });
    }

    // 🔥 IMPORTANT: PUBLIC method (ProductPanel will call this)
    public void loadCartItems() {
        try {
            model.setRowCount(0);
            String query = "SELECT name, quantity, price FROM cart WHERE username=?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                String product = rs.getString("name");
                int qty = rs.getInt("quantity");
                double price = rs.getDouble("price");
                double total = qty * price;
                model.addRow(new Object[]{product, qty, price, total});
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading cart: " + ex.getMessage());
        }
    }
}