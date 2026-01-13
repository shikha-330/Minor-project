package app;

import javax.swing.*;
import java.awt.*;

public class ShopkeeperWindow extends JFrame {

    private CardLayout cardLayout;
    private JPanel cardPanel;
    private String username;

    public ShopkeeperWindow(String username) {
        this.username = username;

        setTitle("Shopkeeper Dashboard - " + username);
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel(new GridLayout(4, 1, 10, 10));
        sidebar.setPreferredSize(new Dimension(200, 0));
        sidebar.setBackground(new Color(40, 55, 71));

        JButton btnOrders = makeButton("Customer Orders");
        JButton btnManage = makeButton("Manage Products");
        JButton btnLogout = makeButton("Logout");

        sidebar.add(btnOrders);
        sidebar.add(btnManage);
        sidebar.add(btnLogout);

        add(sidebar, BorderLayout.WEST);

        // Main Card Layout
        cardLayout = new CardLayout();
        cardPanel = new JPanel(cardLayout);

        ShopkeeperPanel ordersPanel = new ShopkeeperPanel(username);
        ManageProductsPanel managePanel = new ManageProductsPanel(username);

        cardPanel.add(ordersPanel, "Orders");
        cardPanel.add(managePanel, "Manage");

        add(cardPanel, BorderLayout.CENTER);

        // Button Actions
        btnOrders.addActionListener(e -> cardLayout.show(cardPanel, "Orders"));
        btnManage.addActionListener(e -> cardLayout.show(cardPanel, "Manage"));
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        setVisible(true);
    }

    private JButton makeButton(String text) {
        JButton b = new JButton(text);
        b.setFocusPainted(false);
        b.setBackground(new Color(52, 73, 94));
        b.setForeground(Color.WHITE);
        b.setFont(new Font("Segoe UI", Font.BOLD, 14));
        return b;
    }
}

