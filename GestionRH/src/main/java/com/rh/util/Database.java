package com.rh.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Database {
    public static Connection getConnection() {
        // REMPLACEZ 'gestion_rh' par le nom exact de votre base dans phpMyAdmin
        String dbName = "gestion_rh";
        String url = "jdbc:mysql://localhost:3306/" + dbName;
        String user = "root";
        String password = ""; // Par défaut vide sur XAMPP/WAMP

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Connection conn = DriverManager.getConnection(url, user, password);
            System.out.println("Connexion réussie à la base : " + dbName);
            return conn;
        } catch (ClassNotFoundException e) {
            System.err.println("Erreur : Driver MySQL non trouvé ! Vérifiez vos dépendances Maven/lib.");
            return null;
        } catch (SQLException e) {
            System.err.println("Erreur de connexion SQL : " + e.getMessage());
            return null;
        } catch (Exception e) {
            System.err.println("Erreur inconnue : " + e.getMessage());
            return null;
        }
    }
}