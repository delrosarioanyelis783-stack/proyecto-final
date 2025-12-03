package com.sakila.data;

import java.sql.Connection;
import java.sql.DriverManager;

public class DataConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/sakila?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASS = "010504A";

    public static Connection getConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASS);
        } catch (Exception e) {
            throw new RuntimeException("Error en DB: " + e.getMessage());
        }
    }
}



