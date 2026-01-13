package app;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class RegisterFrame extends JFrame {
    JTextField txtUser, txtEmail;
    JPasswordField txtPass, txtConfirm;
    JComboBox<String> cmbRole;
    JButton btnSubmit, btnBack;
    Connection conn;

    public RegisterFrame() {
        conn = DBConnection.getConnection();

        setTitle("Register - AutoMart");
        setSize(450, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(new Color(230, 230, 230));
        setLayout(new GridBagLayout());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Create Account", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        panel.add(lblTitle, gbc);
        gbc.gridwidth = 1;

        JLabel lblUser = new JLabel("Username:");
        JLabel lblEmail = new JLabel("Email:");
        JLabel lblPass = new JLabel("Password:");
        JLabel lblConfirm = new JLabel("Confirm Password:");
        JLabel lblRole = new JLabel("Role:");

        txtUser = new JTextField(15);
        txtEmail = new JTextField(15);
        txtPass = new JPasswordField(15);
        txtConfirm = new JPasswordField(15);
        cmbRole = new JComboBox<>(new String[]{"Customer", "Shopkeeper"});

        gbc.gridy++; gbc.gridx = 0; panel.add(lblUser, gbc);
        gbc.gridx = 1; panel.add(txtUser, gbc);
        gbc.gridy++; gbc.gridx = 0; panel.add(lblEmail, gbc);
        gbc.gridx = 1; panel.add(txtEmail, gbc);
        gbc.gridy++; gbc.gridx = 0; panel.add(lblPass, gbc);
        gbc.gridx = 1; panel.add(txtPass, gbc);
        gbc.gridy++; gbc.gridx = 0; panel.add(lblConfirm, gbc);
        gbc.gridx = 1; panel.add(txtConfirm, gbc);
        gbc.gridy++; gbc.gridx = 0; panel.add(lblRole, gbc);
        gbc.gridx = 1; panel.add(cmbRole, gbc);

        btnSubmit = new JButton("Register");
        btnBack = new JButton("Back");
        JPanel btnPanel = new JPanel();
        btnPanel.setBackground(Color.WHITE);
        btnPanel.add(btnSubmit); btnPanel.add(btnBack);
        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 2;
        panel.add(btnPanel, gbc);

        add(panel);

        btnSubmit.addActionListener(e -> registerUser());
        btnBack.addActionListener(e -> { dispose(); new LoginFrame(); });
        setVisible(true);
    }

    private void registerUser() {
        String username = txtUser.getText().trim();
        String email = txtEmail.getText().trim();
        String pass1 = new String(txtPass.getPassword());
        String pass2 = new String(txtConfirm.getPassword());
        String role = cmbRole.getSelectedItem().toString();

        if (username.isEmpty() || email.isEmpty() || pass1.isEmpty() || pass2.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill all fields!");
            return;
        }
        if (!pass1.equals(pass2)) {
            JOptionPane.showMessageDialog(this, "Passwords do not match!");
            return;
        }

        try {
            PreparedStatement chk = conn.prepareStatement("SELECT * FROM users WHERE username=?");
            chk.setString(1, username);
            ResultSet rs = chk.executeQuery();
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, "Username already exists!");
                return;
            }

            PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users(username,email,password,role) VALUES(?,?,?,?)");
            ps.setString(1, username);
            ps.setString(2, email);
            ps.setString(3, pass1);
            ps.setString(4, role);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Registration Successful!");
            dispose();
            new LoginFrame();

        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database Error!");
        }
    }
}