package com.rh.dao;

import com.rh.model.Salaire;
import com.rh.util.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class SalaireDAO {

    /**
     * NOUVELLE MÉTHODE : Calcule la masse salariale totale (Salaire + Primes)
     * Utilisée par le HomeController pour les statistiques de l'accueil.
     */
    public double getMasseSalarialeTotale() {
        String sql = "SELECT SUM(salaire_base + prime) FROM salaire";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            if (rs.next()) {
                // Retourne la somme totale calculée par SQL
                return rs.getDouble(1);
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
        return 0.0;
    }

    public void ajouter(Salaire s) {
        String sql = "INSERT INTO salaire (employe_id, salaire_base, prime) VALUES (?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, s.getEmployeId());
            pstmt.setDouble(2, s.getSalaireBase());
            pstmt.setDouble(3, s.getPrime());
            pstmt.executeUpdate();
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    public void modifier(Salaire s) {
        String sql = "UPDATE salaire SET salaire_base = ?, prime = ? WHERE id_salaire = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, s.getSalaireBase());
            pstmt.setDouble(2, s.getPrime());
            pstmt.setInt(3, s.getIdSalaire());
            pstmt.executeUpdate();
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    public void supprimer(int idSalaire) {
        String sql = "DELETE FROM salaire WHERE id_salaire = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idSalaire);
            pstmt.executeUpdate();
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    public List<Salaire> listerTout() {
        List<Salaire> liste = new ArrayList<>();
        String sql = "SELECT s.*, e.nom, e.prenom FROM salaire s " +
                "JOIN employe e ON s.employe_id = e.id";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                String nomComplet = rs.getString("nom") + " " + rs.getString("prenom");

                liste.add(new Salaire(
                        rs.getInt("id_salaire"),
                        rs.getInt("employe_id"),
                        nomComplet,
                        rs.getDouble("salaire_base"),
                        rs.getDouble("prime")
                ));
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
        return liste;
    }

    public boolean existeDeja(int empId) {
        String sql = "SELECT COUNT(*) FROM salaire WHERE employe_id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, empId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException ex) { ex.printStackTrace(); }
        return false;
    }

    public boolean employeExiste(int empId) {
        String sql = "SELECT COUNT(*) FROM employe WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, empId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) return rs.getInt(1) > 0;
        } catch (SQLException ex) { ex.printStackTrace(); }
        return false;
    }
}