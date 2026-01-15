package com.rh.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class DBConfig {
    private static Properties properties = new Properties();

    static {
        try (InputStream input = DBConfig.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (input == null) {
                System.out.println("Erreur : Impossible de trouver le fichier db.properties");
            } else {
                properties.load(input);
            }
        } catch (IOException ex) {
            ex.printStackTrace();
        }
    }

    public static String getUrl() { return properties.getProperty("db.url"); }
    public static String getUser() { return properties.getProperty("db.user"); }
    public static String getPassword() { return properties.getProperty("db.password"); }
}