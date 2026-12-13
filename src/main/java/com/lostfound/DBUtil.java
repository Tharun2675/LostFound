package com.lostfound;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBUtil {
    private static final String URL  = System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:4000/lostfound");
    private static final String USER = System.getenv().getOrDefault("DB_USER", "3EUbmQeDtvw6aP6.root");
    private static final String PASS = System.getenv().getOrDefault("DB_PASS", "m8lGQ5rlh8Vi6St6");

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(e);
        }
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
