package app;

import javax.swing.*;
import java.sql.*;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Timer;
import java.util.TimerTask;

/**
 * ReminderScheduler:
 * - scheduleDailyTask checks once per day and triggers only on the last day of month.
 * - Inserts reminder rows into `reminders` table for users who have items in cart and
 *   haven't already got a reminder for that month.
 * - If the currently logged-in user is among those, it will show a popup on the EDT.
 *
 * Usage:
 *   ReminderScheduler.startMonthlyReminder(currentUsername);
 */
public class ReminderScheduler {

    private static Timer timer;

    /**
     * Start the scheduler. Call this once (e.g. in MainWindow constructor).
     * @param currentUser currently logged-in username (used to show local popup)
     */
    public static synchronized void startMonthlyReminder(String currentUser) {
        // if already started, do nothing
        if (timer != null) return;

        timer = new Timer(true);

        // schedule to run once every day (interval = 24 hours)
        long dayMillis = 24L * 60L * 60L * 1000L;

        // Run first time immediately, subsequent runs every 24 hours
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    checkAndSendReminders(currentUser);
                } catch (Throwable t) {
                    t.printStackTrace();
                }
            }
        }, 0, dayMillis);

        System.out.println("ReminderScheduler started (daily check).");
    }

    /**
     * The actual check that runs daily.
     * It runs actions only when today is the last day of the month.
     */
    private static void checkAndSendReminders(String currentUser) {
        LocalDate today = LocalDate.now();
        YearMonth ym = YearMonth.from(today);
        int lastDay = ym.lengthOfMonth();

        // Only proceed on month-end
        if (today.getDayOfMonth() != lastDay) {
            // System.out.println("Not month end: " + today);
            return;
        }

        System.out.println("Month-end detected: " + today + " — checking carts...");

        // For each username present in cart, insert a reminders row for this month if not exists
        try (Connection con = DBConnection.getConnection()) {
            // get distinct usernames who have cart items
            String usersSql = "SELECT DISTINCT username FROM cart";
            try (PreparedStatement psUsers = con.prepareStatement(usersSql);
                 ResultSet rsUsers = psUsers.executeQuery()) {

                while (rsUsers.next()) {
                    String user = rsUsers.getString("username");
                    if (user == null || user.trim().isEmpty()) continue;

                    // check if reminder already inserted for this user in this month/year
                    String checkSql = "SELECT COUNT(*) FROM reminders WHERE username=? AND MONTH(reminder_date)=? AND YEAR(reminder_date)=?";
                    try (PreparedStatement psCheck = con.prepareStatement(checkSql)) {
                        psCheck.setString(1, user);
                        psCheck.setInt(2, today.getMonthValue());
                        psCheck.setInt(3, today.getYear());
                        try (ResultSet rsCheck = psCheck.executeQuery()) {
                            rsCheck.next();
                            int count = rsCheck.getInt(1);
                            if (count > 0) {
                                // reminder already exists for this month — skip
                                continue;
                            }
                        }
                    }

                    // insert new reminder
                    String insertSql = "INSERT INTO reminders (username, reminder_date, status) VALUES (?, ?, 'pending')";
                    try (PreparedStatement psInsert = con.prepareStatement(insertSql)) {
                        psInsert.setString(1, user);
                        psInsert.setDate(2, Date.valueOf(today));
                        psInsert.executeUpdate();
                    }

                    // If the user is the current logged-in user, show popup locally on EDT
                    if (user.equalsIgnoreCase(currentUser)) {
                        SwingUtilities.invokeLater(() -> {
                            String msg = "Reminder: You have items pending in your cart. Please place the order before month end!";
                            JOptionPane.showMessageDialog(null, msg, "Cart Reminder", JOptionPane.INFORMATION_MESSAGE);
                        });
                    }

                    // (Optional) you could also log to console or push notifications
                    System.out.println("Inserted reminder for user: " + user + " date: " + today);
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    /**
     * Stop scheduler (useful when application exits)
     */
    public static synchronized void stop() {
        if (timer != null) {
            timer.cancel();
            timer = null;
            System.out.println("ReminderScheduler stopped.");
        }
    }
}