package com.rh.dao;

import com.rh.model.Employe;
import com.rh.model.Projet;
import com.rh.util.Database;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class ProjetDAO {

    /**
     * Ajoute un nouveau projet incluant le bénéfice estimé
     */
    public void ajouterProjet(Projet p) {
        // Ajout du champ bénéfice dans la requête INSERT
        String sql = "INSERT INTO projet (nom_projet, description, date_debut, benefice) VALUES (?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, p.getNomProjet());
            pstmt.setString(2, p.getDescription());
            pstmt.setDate(3, Date.valueOf(p.getDateDebut()));
            pstmt.setDouble(4, p.getBenefice()); // Nouveau paramètre
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /**
     * Liste tous les projets avec leurs bénéfices respectifs
     */
    public ObservableList<Projet> listerProjets() {
        ObservableList<Projet> liste = FXCollections.observableArrayList();
        String sql = "SELECT * FROM projet";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                // Utilisation du constructeur Projet mis à jour avec 5 arguments
                liste.add(new Projet(
                        rs.getInt("id"),
                        rs.getString("nom_projet"),
                        rs.getString("description"),
                        rs.getDate("date_debut").toLocalDate(),
                        rs.getDouble("benefice") // Récupération du bénéfice
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    /**
     * Calcule la somme totale des bénéfices de tous les projets
     * Méthode clé pour le diagramme de comparaison Dépenses vs Bénéfices
     */
    public double getTotalBenefices() {
        String sql = "SELECT SUM(benefice) FROM projet";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getDouble(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0.0;
    }

    /**
     * Affecte un employé à un projet
     */
    public void affecterEmploye(int idEmp, int idProj) {
        String sql = "INSERT IGNORE INTO affectation (id_employe, id_projet) VALUES (?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idEmp);
            pstmt.setInt(2, idProj);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /**
     * Liste les employés travaillant sur un projet spécifique
     */
    public ObservableList<Employe> listerEmployesParProjet(int idProjet) {
        ObservableList<Employe> liste = FXCollections.observableArrayList();
        String sql = "SELECT e.* FROM employe e JOIN affectation a ON e.id = a.id_employe WHERE a.id_projet = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idProjet);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                liste.add(new Employe(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getDate("dateNaissance") != null ? rs.getDate("dateNaissance").toLocalDate() : null,
                        rs.getString("telephone"),
                        rs.getString("email"),
                        rs.getString("imagePath"),
                        null,
                        rs.getBoolean("is_discipline")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    /**
     * Supprime une affectation spécifique
     */
    public void supprimerAffectation(int idEmp, int idProj) {
        String sql = "DELETE FROM affectation WHERE id_employe = ? AND id_projet = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idEmp);
            pstmt.setInt(2, idProj);
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    /**
     * Utilisé par StatistiquesController
     */
    public int getNombreProjets() {
        return getTotalProjetsActifs();
    }

    /**
     * Retourne le nombre total de projets actifs
     */
    public int getTotalProjetsActifs() {
        String sql = "SELECT COUNT(*) FROM projet";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    /**
     * Supprime un projet et ses affectations liées (Transaction SQL)
     */
    public void supprimerProjet(int idProjet) {
        String sqlAffectations = "DELETE FROM affectation WHERE id_projet = ?";
        String sqlProjet = "DELETE FROM projet WHERE id = ?";

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlAffectations);
                 PreparedStatement ps2 = conn.prepareStatement(sqlProjet)) {

                ps1.setInt(1, idProjet);
                ps1.executeUpdate();

                ps2.setInt(1, idProjet);
                ps2.executeUpdate();

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }
}