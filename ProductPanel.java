 package app;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.sql.*;

public class ProductPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtSearch;
    private Connection con;
    private String username;

    // 🔥 IMPORTANT: CartPanel ka reference
    private CartPanel cartPanel;

    // 🔥 Constructor modified
    public ProductPanel(String username, CartPanel cartPanel) {
        this.username = username;
        this.cartPanel = cartPanel;

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 245, 245));
        setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        con = DBConnection.getConnection();

        // ---------------- TOP UI ----------------
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(245, 245, 245));

        JLabel lblTitle = new JLabel("📦 Product List", SwingConstants.LEFT);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        topPanel.add(lblTitle, BorderLayout.WEST);

        JPanel searchPanel = new JPanel(new BorderLayout(8, 8));
        searchPanel.setBackground(new Color(245, 245, 245));

        JLabel searchIcon = new JLabel("🔍");
        searchIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        searchPanel.add(searchIcon, BorderLayout.WEST);

        txtSearch = new JTextField("Enter product name...");
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtSearch.setForeground(Color.GRAY);
        searchPanel.add(txtSearch, BorderLayout.CENTER);

        JButton btnSearch = new JButton("Search");
        styleButton(btnSearch);
        btnSearch.setPreferredSize(new Dimension(120, 38));
        searchPanel.add(btnSearch, BorderLayout.EAST);
        topPanel.add(searchPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // ---------------- TABLE ----------------
        model = new DefaultTableModel(new String[]{"Product ID", "Product Name", "Price (₹)", "Stock"}, 0);
        table = new JTable(model);
        table.setRowHeight(28);

        JScrollPane scroll = new JScrollPane(table);
        add(scroll, BorderLayout.CENTER);

        // ---------------- BOTTOM BUTTON ----------------
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        bottomPanel.setBackground(new Color(245, 245, 245));

        JButton btnAddToCart = new JButton("🛒 Add to Cart");
        styleButton(btnAddToCart);
        bottomPanel.add(btnAddToCart);
        add(bottomPanel, BorderLayout.SOUTH);

        loadProducts();

        btnAddToCart.addActionListener(e -> addToCart());
        btnSearch.addActionListener(e -> searchProduct());
    }

    private void styleButton(JButton b) {
        b.setBackground(new Color(41, 128, 185));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        b.setFocusPainted(false);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void loadProducts() {
        try {
            model.setRowCount(0);
            String sql = "SELECT * FROM products";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("stock")
                });
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // 🔥 FIXED: Add to Cart + Instant Cart Refresh
    private void addToCart() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a product to add to cart!");
            return;
        }

        String productName = model.getValueAt(row, 1).toString();
        double price = (double) model.getValueAt(row, 2);

        try {
            con = DBConnection.getConnection();
            String sql = "INSERT INTO cart (username, name, quantity, price) VALUES (?, ?, 1, ?)";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, productName);
            ps.setDouble(3, price);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, productName + " added to cart!");

            
SwingUtilities.getWindowAncestor(this)
    .setVisible(true);

MainWindow mw = (MainWindow) SwingUtilities.getWindowAncestor(this);
mw.refreshDashboard();

            // 🔥 MOST IMPORTANT — CART REFRESH
            if (cartPanel != null) {
                cartPanel.loadCartItems();
            }

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error adding to cart: " + ex.getMessage());
        }
    }

    private void searchProduct() {
        String query = txtSearch.getText().trim().toLowerCase();
        if (query.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter product name to search!");
            return;
        }

        try {
            String sql = "SELECT * FROM products WHERE LOWER(name) LIKE ?";
            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, "%" + query + "%");
            ResultSet rs = ps.executeQuery();

            model.setRowCount(0);
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getDouble("price"),
                        rs.getInt("stock")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
 {
    
 }
}
