package com.rh.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    public static Connection getConnection() {
        try {
            // On récupère les infos depuis DBConfig
            String url = DBConfig.getUrl();
            String user = DBConfig.getUser();
            String password = DBConfig.getPassword();

            return DriverManager.getConnection(url, user, password);
        } catch (SQLException e) {
            System.out.println("Erreur de connexion : " + e.getMessage());
            return null;
        }
    }
}