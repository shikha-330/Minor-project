package app;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class LoginFrame extends JFrame {
    JTextField txtUser;
    JPasswordField txtPass;
    JButton btnLogin, btnRegister;
    Image backgroundImage;

    public LoginFrame() {
        setTitle("Login - AutoMart");
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);


        // ✅ Custom panel with paintComponent to draw image
        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this); // auto resize
            }
        };
        backgroundPanel.setLayout(new GridBagLayout());

        // ✅ Inner login form panel
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(new Color(255, 255, 255, 180)); // semi-transparent
        p.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("AutoMart Login", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        p.add(lblTitle, gbc);
        gbc.gridwidth = 1;

        txtUser = new JTextField(15);
        txtPass = new JPasswordField(15);

        gbc.gridy++; gbc.gridx = 0; p.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; p.add(txtUser, gbc);
        gbc.gridy++; gbc.gridx = 0; p.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; p.add(txtPass, gbc);

        btnLogin = new JButton("Login");
        btnRegister = new JButton("Register");

        JPanel btnPanel = new JPanel();
        btnPanel.setOpaque(false);
        btnPanel.add(btnLogin);
        btnPanel.add(btnRegister);

        gbc.gridy++; gbc.gridx = 0; gbc.gridwidth = 2;
        p.add(btnPanel, gbc);

        // ✅ Add login panel inside background
        backgroundPanel.add(p);
        setContentPane(backgroundPanel);

        // ✅ Button actions
        btnLogin.addActionListener(e -> loginUser());
        btnRegister.addActionListener(e -> {
            dispose();
            new RegisterFrame();
        });

        setVisible(true);
    }

    private void loginUser() {
        String u = txtUser.getText().trim();
        String p = new String(txtPass.getPassword()).trim();
        if (u.isEmpty() || p.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter credentials");
            return;
        }

        try (Connection con = DBConnection.getConnection()) {
            PreparedStatement ps = con.prepareStatement("SELECT role FROM users WHERE username=? AND password=?");
            ps.setString(1, u);
            ps.setString(2, p);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                String role = rs.getString("role");
                JOptionPane.showMessageDialog(this, "Welcome " + u + " (" + role + ")");
                dispose();
                if (role.equalsIgnoreCase("Shopkeeper"))
                    new ShopkeeperWindow(u);
                else
                    new MainWindow(u);
            } else {
                JOptionPane.showMessageDialog(this, "Invalid login!");
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public static void main(String[] a) {
        new LoginFrame();
    }
}