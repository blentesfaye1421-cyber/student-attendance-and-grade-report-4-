package dao;

import java.sql.*;

public class DBconnection {
    // Change 'your_actual_database_name' to your actual database name
    private static final String URL = "jdbc:mysql://localhost:3306/student_attendance_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";  // Your MySQL password (leave empty if no password)
    
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            throw new SQLException("MySQL JDBC Driver not found");
        }
    }
}