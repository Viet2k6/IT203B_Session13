package common;

import java.sql.*;
public class DBContext {
    private static final String URL = "jdbc:mysql://127.0.0.1:3306/session13_db";
    private static final String USER = "root";
    private static final String PASS = "Viet2006";
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}