package app;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class ManageProductsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private JTextField txtName, txtPrice, txtStock;
    private JComboBox<String> cmbStatus;
    private Connection conn;

    public ManageProductsPanel(final String username) {

        try {
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/ecommerce_db", 
                "root", 
                "shikha"
            );
        } catch (SQLException e) {
            e.printStackTrace();
        }

        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // TITLE
        JLabel lbl = new JLabel("Manage Products", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        add(lbl, BorderLayout.NORTH);

        // TABLE
        model = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Stock", "Status"}, 0);
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // FORM PANEL (BOTTOM)
        JPanel bottomPanel = new JPanel(new BorderLayout());

        // INPUT FORM PANEL
        JPanel form = new JPanel(new GridLayout(2, 4, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        form.setBackground(new Color(240, 240, 240));

        txtName = new JTextField();
        txtPrice = new JTextField();
        txtStock = new JTextField();
        cmbStatus = new JComboBox<>(new String[]{"Available", "Out of Stock"});

        form.add(new JLabel("Name:"));
        form.add(txtName);
        form.add(new JLabel("Price:"));
        form.add(txtPrice);
        form.add(new JLabel("Stock:"));
        form.add(txtStock);
        form.add(new JLabel("Status:"));
        form.add(cmbStatus);

        bottomPanel.add(form, BorderLayout.CENTER);

        // BUTTON PANEL
        JPanel buttons = new JPanel();
        buttons.setBackground(new Color(230, 230, 230));

        JButton addBtn = new JButton("Add");
        JButton updBtn = new JButton("Update");
        JButton delBtn = new JButton("Delete");
        JButton makeAvail = new JButton("Mark Available");
        JButton makeOut = new JButton("Mark Out of Stock");

        buttons.add(addBtn);
        buttons.add(updBtn);
        buttons.add(delBtn);
        buttons.add(makeAvail);
        buttons.add(makeOut);

        bottomPanel.add(buttons, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        loadProducts();

        addBtn.addActionListener(e -> addProduct());
        updBtn.addActionListener(e -> updateProduct());
        delBtn.addActionListener(e -> deleteProduct());
        makeAvail.addActionListener(e -> changeStatus("Available"));
        makeOut.addActionListener(e -> changeStatus("Out of Stock"));
    }

    private void loadProducts() {
        model.setRowCount(0);
        try {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM products");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getDouble("price"),
                    rs.getInt("stock"),
                    rs.getString("status")
                });
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void addProduct() {
        try {
            String name = txtName.getText().trim();
            String priceStr = txtPrice.getText().trim();
            String stockStr = txtStock.getText().trim();
            String status = cmbStatus.getSelectedItem().toString();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter product name!");
                return;
            }
            if (priceStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter price!");
                return;
            }
            if (stockStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter stock!");
                return;
            }

            double price = Double.parseDouble(priceStr);
            int stock = Integer.parseInt(stockStr);

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO products(name, price, stock, status) VALUES (?, ?, ?, ?)"
            );

            ps.setString(1, name);
            ps.setDouble(2, price);
            ps.setInt(3, stock);
            ps.setString(4, status);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Product Added!");
            loadProducts();

            txtName.setText("");
            txtPrice.setText("");
            txtStock.setText("");

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error Adding Product!");
        }
    }

    private void updateProduct() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product to update!");
            return;
        }

        try {
            int id = (int) model.getValueAt(row, 0);

            PreparedStatement ps = conn.prepareStatement(
                "UPDATE products SET name=?, price=?, stock=?, status=? WHERE id=?"
            );

            ps.setString(1, txtName.getText());
            ps.setDouble(2, Double.parseDouble(txtPrice.getText()));
            ps.setInt(3, Integer.parseInt(txtStock.getText()));
            ps.setString(4, cmbStatus.getSelectedItem().toString());
            ps.setInt(5, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Product Updated!");
            loadProducts();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void deleteProduct() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product to delete!");
            return;
        }

        try {
            int id = (int) model.getValueAt(row, 0);

            PreparedStatement ps = conn.prepareStatement("DELETE FROM products WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Deleted!");
            loadProducts();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    private void changeStatus(String newStatus) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a product first!");
            return;
        }

        try {
            int id = (int) model.getValueAt(row, 0);
            PreparedStatement ps = conn.prepareStatement(
                "UPDATE products SET status=? WHERE id=?"
            );

            ps.setString(1, newStatus);
            ps.setInt(2, id);
            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Status Updated!");
            loadProducts();

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}