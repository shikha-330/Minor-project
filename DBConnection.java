package app;

import java.sql.*;

public class DBConnection {

    public static Connection getConnection() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(
                    "jdbc:mysql://localhost:3306/ecommerce_db",
                    "root",
                    "shikha"
            );
        } catch (Exception e) {
            e.printStackTrace();
        }
        return con;   // ✔ always new connection
    }
}