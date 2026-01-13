package app;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class PaymentPanel extends JPanel {
    private JLabel lblAmount;
    private double totalAmount;
    private Connection con;
    private MainWindow window;

    public PaymentPanel(MainWindow window) {
        this.window = window;
        con = DBConnection.getConnection();

        setLayout(null);
        setBackground(new Color(245, 245, 245));

        JLabel lblTitle = new JLabel("💳 Payment Options", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setBounds(180, 30, 400, 30);
        add(lblTitle);

        lblAmount = new JLabel("Total Amount: ₹0.00", SwingConstants.CENTER);
        lblAmount.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblAmount.setBounds(200, 80, 400, 30);
        add(lblAmount);

        // Payment Options
        JRadioButton cod = new JRadioButton("Cash on Delivery");
        JRadioButton upi = new JRadioButton("UPI Payment");
        cod.setBounds(280, 130, 200, 30);
        upi.setBounds(280, 170, 200, 30);
        cod.setBackground(new Color(245,245,245));
        upi.setBackground(new Color(245,245,245));

        ButtonGroup group = new ButtonGroup();
        group.add(cod);
        group.add(upi);
        add(cod);
        add(upi);

        JButton btnPay = new JButton("Confirm Payment");
        btnPay.setBounds(290, 230, 160, 35);
        styleButton(btnPay);
        add(btnPay);

        btnPay.addActionListener(e -> {
            String method = cod.isSelected() ? "Cash on Delivery" : upi.isSelected() ? "UPI" : "";
            if (method.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please select a payment method!");
                return;
            }

            if (totalAmount <= 0) {
                JOptionPane.showMessageDialog(this, "No items found in cart!");
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Confirm payment of ₹" + totalAmount + " using " + method + "?",
                    "Confirm Payment", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                placeOrder(method);
            }
        });
    }

    private void styleButton(JButton b) {
        b.setBackground(new Color(46, 134, 193));
        b.setForeground(Color.WHITE);
        b.setFocusPainted(false);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
    }
private void placeOrder(String method) {
    try {
        String user = window.getCurrentUser();

        // 1️⃣ Get cart items
        String getCart = "SELECT name, quantity, price FROM cart WHERE username=?";
        PreparedStatement ps1 = con.prepareStatement(getCart);
        ps1.setString(1, user);
        ResultSet rs = ps1.executeQuery();

        // 2️⃣ Insert each item into shopkeeper_orders
        String insert = "INSERT INTO shopkeeper_orders " +
                "(user_name, product_name, quantity, total_amount, payment_method, status) " +
                "VALUES (?, ?, ?, ?, ?, 'Pending')";
        PreparedStatement ps2 = con.prepareStatement(insert);

        while (rs.next()) {
            ps2.setString(1, user);
            ps2.setString(2, rs.getString("name"));
            ps2.setInt(3, rs.getInt("quantity"));
            double total = rs.getInt("quantity") * rs.getDouble("price");
            ps2.setDouble(4, total);
            ps2.setString(5, method);
            ps2.executeUpdate();
        }

        // 3️⃣ Clear user cart
        PreparedStatement clear = con.prepareStatement("DELETE FROM cart WHERE username=?");
        clear.setString(1, user);
        clear.executeUpdate();

        JOptionPane.showMessageDialog(this, "Order placed successfully!");

        window.showPanel("Dashboard");

    } catch (Exception e) {
        e.printStackTrace();
        JOptionPane.showMessageDialog(this, "Error while processing payment!");
    }
}
    public void setAmount(double amt) {
        this.totalAmount = amt;
        lblAmount.setText("Total Amount: ₹" + amt);
    }
}