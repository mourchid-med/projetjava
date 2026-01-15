package com.rh.dao;

import com.rh.model.Equipement;
import com.rh.util.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class EquipementDAO {

    // MÉTHODE POUR AJOUTER (C'est celle qui te manque !)
    public void addEquipement(Equipement eq) {
        String sql = "INSERT INTO equipements (nom_materiel, type, etat) VALUES (?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, eq.getNomMateriel());
            pstmt.setString(2, eq.getType());
            pstmt.setString(3, eq.getEtat());

            pstmt.executeUpdate();
            System.out.println("Équipement ajouté avec succès en BDD !");
        } catch (SQLException e) {
            System.err.println("Erreur SQL lors de l'ajout : " + e.getMessage());
            e.printStackTrace();
        }
    }

    // MÉTHODE POUR LIRE (Affichage)
    public ObservableList<Equipement> getAllEquipements() {
        ObservableList<Equipement> liste = FXCollections.observableArrayList();
        String sql = "SELECT * FROM equipements";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                liste.add(new Equipement(
                        rs.getInt("id"),
                        rs.getString("nom_materiel"),
                        rs.getString("type"),
                        rs.getString("etat"),
                        rs.getInt("id_employe")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return liste;
    }

    // MÉTHODE POUR SUPPRIMER
    public void deleteEquipement(int id) {
        String sql = "DELETE FROM equipements WHERE id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // MÉTHODE POUR MODIFIER
    public void updateEquipement(Equipement eq) {
        String sql = "UPDATE equipements SET nom_materiel=?, type=?, etat=? WHERE id=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, eq.getNomMateriel());
            pstmt.setString(2, eq.getType());
            pstmt.setString(3, eq.getEtat());
            pstmt.setInt(4, eq.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}