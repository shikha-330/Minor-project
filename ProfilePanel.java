package app;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class ProfilePanel extends JPanel {
    private JTextField txtName, txtEmail, txtPhone, txtRole, txtAddress;
    private Connection conn;
    private String username;
    private MainWindow window;

    public ProfilePanel(MainWindow window, Connection conn, String username) {
        this.window = window;
        this.conn = conn;
        this.username = username;

       setLayout(new GridBagLayout());
setOpaque(false); 
ImageIcon icon = new ImageIcon("C:/Users/bajpa/OneDrive/Desktop/minor/src/app/candy-8962561_1280.png");
JLabel bg = new JLabel(icon);
bg.setBounds(0, 0, icon.getIconWidth(), icon.getIconHeight());
add(bg);
bg.setLayout(new GridBagLayout()); // components will be added on top

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("User Profile", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        add(lblTitle, gbc);

        JLabel lblName = new JLabel("Full Name:");
        JLabel lblEmail = new JLabel("Email:");
        JLabel lblPhone = new JLabel("Phone:");
        JLabel lblRole = new JLabel("User Role:");
        JLabel lblAddress = new JLabel("Address:");

        txtName = new JTextField();
        txtEmail = new JTextField();
        txtPhone = new JTextField();
        txtRole = new JTextField();
        txtAddress = new JTextField();

        txtRole.setEditable(false);

        gbc.gridwidth = 1;
        gbc.gridy = 1; gbc.gridx = 0; add(lblName, gbc); gbc.gridx = 1; add(txtName, gbc);
        gbc.gridy = 2; gbc.gridx = 0; add(lblEmail, gbc); gbc.gridx = 1; add(txtEmail, gbc);
        gbc.gridy = 3; gbc.gridx = 0; add(lblPhone, gbc); gbc.gridx = 1; add(txtPhone, gbc);
        gbc.gridy = 4; gbc.gridx = 0; add(lblRole, gbc); gbc.gridx = 1; add(txtRole, gbc);
        gbc.gridy = 5; gbc.gridx = 0; add(lblAddress, gbc); gbc.gridx = 1; add(txtAddress, gbc);

        JButton btnEdit = new JButton("Edit Profile");
        JButton btnSave = new JButton("Save Changes");
        JButton btnLogout = new JButton("Logout");

        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(new Color(245, 245, 245));
        btnPanel.add(btnEdit);
        btnPanel.add(btnSave);
        btnPanel.add(btnLogout);

        gbc.gridy = 6; gbc.gridx = 0; gbc.gridwidth = 2; add(btnPanel, gbc);

        loadUserData();

        btnEdit.addActionListener(e -> {
            txtName.setEditable(true);
            txtEmail.setEditable(true);
            txtPhone.setEditable(true);
            txtAddress.setEditable(true);
            JOptionPane.showMessageDialog(this, "You can now edit your details.");
        });

        btnSave.addActionListener(e -> updateUserData());
        btnLogout.addActionListener(e -> {
            int c = JOptionPane.showConfirmDialog(this, "Logout now?", "Confirm", JOptionPane.YES_NO_OPTION);
            if (c == JOptionPane.YES_OPTION) {
                SwingUtilities.getWindowAncestor(this).dispose();
                new LoginFrame();
            }
        });
    }

    private void loadUserData() {
        try {
            String query = "SELECT username, email, phone, role FROM users WHERE username = ?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                txtName.setText(rs.getString("username"));
                txtEmail.setText(rs.getString("email"));
                txtPhone.setText(rs.getString("phone"));
                txtRole.setText(rs.getString("role"));
               txtAddress.setText(rs.getString("role"));
            }

            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void updateUserData() {
        try {
            String query = "UPDATE users SET username=?, email=?, phone=? WHERE username=?";
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, txtName.getText());
            ps.setString(2, txtEmail.getText());
            ps.setString(3, txtPhone.getText());
           // ps.setString(4, txtAddress.getText());
            ps.setString(5, username);
            int updated = ps.executeUpdate();
            ps.close();

            if (updated > 0) {
                JOptionPane.showMessageDialog(this, "Profile updated successfully!");
                txtName.setEditable(false);
                txtEmail.setEditable(false);
                txtPhone.setEditable(false);
                txtAddress.setEditable(false);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}