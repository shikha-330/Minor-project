package app;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;

public class MainWindow extends JFrame {

    private CardLayout cardLayout;
    private JPanel cardPanel;
    private String username;
    private Connection conn;

    private CartPanel cartPanel;
    private ProductPanel productPanel;
    private PaymentPanel paymentPanel;

    public MainWindow(String username) {
        this.username = username;
        this.conn = DBConnection.getConnection();

        // ---------- START REMINDER SCHEDULER ----------
        ReminderScheduler.startMonthlyReminder(this.username);
        // ------------------------------------------------

        setTitle("AutoMart Dashboard - " + username);
        setSize(950, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setLayout(new BorderLayout());

        // ---------------- SIDEBAR ----------------
        JPanel sidebar = new JPanel();
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(new Color(40, 55, 71));
        sidebar.setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("AutoMart", SwingConstants.CENTER);
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setBorder(BorderFactory.createEmptyBorder(15, 0, 20, 0));
        sidebar.add(lblTitle, BorderLayout.NORTH);

        String[] btnNames = {"Dashboard", "Products", "My Cart", "Payment", "Profile"};
        JPanel btnPanel = new JPanel(new GridLayout(btnNames.length + 1, 1, 10, 10));
        btnPanel.setBackground(new Color(40, 55, 71));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JButton[] temp = new JButton[btnNames.length];
        JButton btnDashboard, btnProducts, btnCart, btnPayment, btnProfile;

        for (int i = 0; i < btnNames.length; i++) {
            temp[i] = new JButton(btnNames[i]);
            styleButton(temp[i]);
            btnPanel.add(temp[i]);
        }

        btnDashboard = temp[0];
        btnProducts = temp[1];
        btnCart = temp[2];
        btnPayment = temp[3];
        btnProfile = temp[4];

        // ---------------- MAIN PANEL ----------------
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        DashboardPanel dashboardPanel = new DashboardPanel(username);
        cartPanel = new CartPanel(this, username);
        productPanel = new ProductPanel(username, cartPanel);
        paymentPanel = new PaymentPanel(this);
        ProfilePanel profilePanel = new ProfilePanel(this, conn, username);

        cardPanel.add(dashboardPanel, "Dashboard");
        cardPanel.add(productPanel, "Products");
        cardPanel.add(cartPanel, "Cart");
        cardPanel.add(paymentPanel, "Payment");
        cardPanel.add(profilePanel, "Profile");

        // ---------- REMINDERS BUTTON (PAYMENT ke baad) ----------
        JButton btnReminders = new JButton("Reminders");
        styleButton(btnReminders);
        btnPanel.add(btnReminders);

        RemindersPanel remindersPanel = new RemindersPanel(username);
        cardPanel.add(remindersPanel, "Reminders");

        btnReminders.addActionListener(e -> showPanel("Reminders"));
        // ---------------------------------------------------------

        sidebar.add(btnPanel, BorderLayout.CENTER);

        JButton btnLogout = new JButton("Logout");
        btnLogout.setFocusPainted(false);
        btnLogout.setBackground(new Color(192, 57, 43));
        btnLogout.setForeground(Color.WHITE);
        btnLogout.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnLogout.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        sidebar.add(btnLogout, BorderLayout.SOUTH);

        add(sidebar, BorderLayout.WEST);
        add(cardPanel, BorderLayout.CENTER);

        // ---------------- BUTTON ACTIONS ----------------
        btnDashboard.addActionListener(e -> showPanel("Dashboard"));
        btnProducts.addActionListener(e -> showPanel("Products"));
        btnCart.addActionListener(e -> showPanel("Cart"));
        btnPayment.addActionListener(e -> showPanel("Payment"));
        btnProfile.addActionListener(e -> showPanel("Profile"));

        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this,
                    "Do you really want to logout?",
                    "Confirm", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame();
            }
        });

        setVisible(true);
    }

    private void styleButton(JButton btn) {
        btn.setFocusPainted(false);
        btn.setBackground(new Color(52, 73, 94));
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
    }

    public void refreshDashboard() {
        Component comp = cardPanel.getComponent(0);
        if (comp instanceof DashboardPanel) {
            ((DashboardPanel) comp).reload();
        }
    }

    public void showPanel(String name) {
        cardLayout.show(cardPanel, name);
    }

    public Connection getConnection() {
        return conn;
    }

    public String getCurrentUser() {
        return username;
    }

    public PaymentPanel getPaymentPanel() {
        return paymentPanel;
    }

    public void clearCart() {
        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("DELETE FROM cart WHERE username = ?");
            ps.setString(1, username);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}