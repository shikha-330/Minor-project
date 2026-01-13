package app;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class RemindersPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;
    private String username;
    private Connection conn;

    /**
     * @param username current user (Shopkeeper sees all)
     */
    public RemindersPanel(String username) {
        this.username = username;
        this.conn = DBConnection.getConnection();
        setLayout(new BorderLayout(10,10));
        setBorder(BorderFactory.createEmptyBorder(20,20,20,20));
        setBackground(new Color(245,245,245));

        JLabel title = new JLabel("Reminders", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        add(title, BorderLayout.NORTH);

        String[] cols = {"ID", "Username", "Reminder Date", "Status", "Created At"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnRefresh = new JButton("Refresh");
        JButton btnMarkSent = new JButton("Mark as Sent");
        btns.add(btnRefresh);
        btns.add(btnMarkSent);
        add(btns, BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadReminders());
        btnMarkSent.addActionListener(e -> markSelectedAsSent());

        loadReminders();
    }

    private void loadReminders() {
        model.setRowCount(0);
        try {
            String sql;
            if (isShopkeeper()) {
                sql = "SELECT id, username, reminder_date, status, created_at FROM reminders ORDER BY reminder_date DESC";
            } else {
                sql = "SELECT id, username, reminder_date, status, created_at FROM reminders WHERE username=? ORDER BY reminder_date DESC";
            }

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                if (!isShopkeeper()) ps.setString(1, username);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        model.addRow(new Object[]{
                                rs.getInt("id"),
                                rs.getString("username"),
                                rs.getDate("reminder_date"),
                                rs.getString("status"),
                                rs.getTimestamp("created_at")
                        });
                    }
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading reminders: " + ex.getMessage());
        }
    }

    private boolean isShopkeeper() {
        // Simple role-check — adjust if you have a role lookup function
        // Here we assume shopkeeper username is exactly "shopkeeper" or roles are stored elsewhere
        // Better: fetch role from users table. For simplicity:
        return username.equalsIgnoreCase("shopkeeper") || username.equalsIgnoreCase("admin");
    }

    private void markSelectedAsSent() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a reminder first.");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        try {
            PreparedStatement ps = conn.prepareStatement("UPDATE reminders SET status='sent' WHERE id=?");
            ps.setInt(1, id);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Marked as sent.");
            loadReminders();
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error updating: " + ex.getMessage());
        }
    }
}
