package com.rh.dao;

import com.rh.model.Service;
import com.rh.util.Database;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class ServiceDAO {

    public void ajouterService(Service s) {
        String sql = "INSERT INTO service (nom_service, description) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, s.getNomService());
            pstmt.setString(2, s.getDescription());
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /**
     * Cette méthode est utilisée par le HomeController (Ligne 86)
     */
    public ObservableList<Service> listerTout() {
        return listerServices(); // On appelle simplement la méthode principale
    }

    /**
     * Cette méthode est utilisée par le StatistiquesController (Lignes 44 et 73)
     */
    public ObservableList<Service> listerServices() {
        ObservableList<Service> liste = FXCollections.observableArrayList();
        String sql = "SELECT * FROM service";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Service(
                        rs.getInt("id"),
                        rs.getString("nom_service"),
                        rs.getString("description")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }
}