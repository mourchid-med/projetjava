package com.rh.dao;

import com.rh.model.Employe;
import com.rh.model.Service;
import com.rh.model.Projet;
import com.rh.util.Database;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import java.sql.*;

public class EmployeDAO {

    /**
     * Liste tous les employés avec leurs services et l'état de discipline
     */
    public ObservableList<Employe> listerTout() {
        ObservableList<Employe> liste = FXCollections.observableArrayList();
        String sql = "SELECT e.*, s.id AS service_id, s.nom_service, s.description AS desc_service " +
                "FROM employe e LEFT JOIN service s ON e.id_service = s.id";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                Service service = null;
                int sId = rs.getInt("service_id");
                if (!rs.wasNull()) {
                    service = new Service(sId, rs.getString("nom_service"), rs.getString("desc_service"));
                }

                liste.add(new Employe(
                        rs.getInt("id"),
                        rs.getString("nom"),
                        rs.getString("prenom"),
                        rs.getDate("dateNaissance") != null ? rs.getDate("dateNaissance").toLocalDate() : null,
                        rs.getString("telephone"),
                        rs.getString("email"),
                        rs.getString("imagePath"),
                        service,
                        rs.getBoolean("is_discipline")
                ));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return liste;
    }

    /**
     * Récupère un employé spécifique par son ID
     */
    public Employe getEmployeById(int id) {
        String sql = "SELECT e.*, s.id AS service_id, s.nom_service, s.description AS desc_service " +
                "FROM employe e LEFT JOIN service s ON e.id_service = s.id WHERE e.id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Service service = null;
                    int sId = rs.getInt("service_id");
                    if (!rs.wasNull()) {
                        service = new Service(sId, rs.getString("nom_service"), rs.getString("desc_service"));
                    }
                    return new Employe(
                            rs.getInt("id"), rs.getString("nom"), rs.getString("prenom"),
                            rs.getDate("dateNaissance") != null ? rs.getDate("dateNaissance").toLocalDate() : null,
                            rs.getString("telephone"), rs.getString("email"), rs.getString("imagePath"),
                            service, rs.getBoolean("is_discipline")
                    );
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    public void ajouter(Employe emp) {
        String sql = "INSERT INTO employe (nom, prenom, dateNaissance, telephone, email, imagePath, id_service, is_discipline) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            remplirPreparedStatement(pstmt, emp);
            pstmt.setBoolean(8, emp.isDiscipline());
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void update(Employe emp) {
        String sql = "UPDATE employe SET nom=?, prenom=?, dateNaissance=?, telephone=?, email=?, imagePath=?, id_service=?, is_discipline=? WHERE id=?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            remplirPreparedStatement(pstmt, emp);
            pstmt.setBoolean(8, emp.isDiscipline());
            pstmt.setInt(9, emp.getId());
            pstmt.executeUpdate();
        } catch (SQLException e) { e.printStackTrace(); }
    }

    public void delete(int id) {
        String sqlAffectations = "DELETE FROM affectation WHERE id_employe = ?";
        String sqlEmploye = "DELETE FROM employe WHERE id = ?";

        try (Connection conn = Database.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(sqlAffectations);
                 PreparedStatement ps2 = conn.prepareStatement(sqlEmploye)) {
                ps1.setInt(1, id);
                ps1.executeUpdate();
                ps2.setInt(1, id);
                ps2.executeUpdate();
                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
            }
        } catch (SQLException e) { e.printStackTrace(); }
    }

    private void remplirPreparedStatement(PreparedStatement pstmt, Employe emp) throws SQLException {
        pstmt.setString(1, emp.getNom());
        pstmt.setString(2, emp.getPrenom());
        pstmt.setDate(3, emp.getDateNaissance() != null ? Date.valueOf(emp.getDateNaissance()) : null);
        pstmt.setString(4, emp.getTelephone());
        pstmt.setString(5, emp.getEmail());
        pstmt.setString(6, emp.getImagePath());
        if (emp.getService() != null) {
            pstmt.setInt(7, emp.getService().getId());
        } else {
            pstmt.setNull(7, Types.INTEGER);
        }
    }

    // --- CORRECTION CI-DESSOUS (Relations Projets) ---

    /**
     * Récupère la liste des projets avec le bénéfice (Correction de l'erreur constructeur)
     */
    public ObservableList<Projet> listerProjetsParEmploye(int idEmploye) {
        ObservableList<Projet> projets = FXCollections.observableArrayList();
        // Modification de la requête pour inclure le bénéfice
        String sql = "SELECT p.* FROM projet p JOIN affectation a ON p.id = a.id_projet WHERE a.id_employe = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idEmploye);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    // CORRECTION : Ajout du 5ème argument : rs.getDouble("benefice")
                    projets.add(new Projet(
                            rs.getInt("id"),
                            rs.getString("nom_projet"),
                            rs.getString("description"),
                            rs.getDate("date_debut").toLocalDate(),
                            rs.getDouble("benefice") // <--- Ajouté ici
                    ));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return projets;
    }

    public int getNombreEmployes() {
        String sql = "SELECT COUNT(*) FROM employe";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public int getNombreEmployesParService(int idService) {
        String sql = "SELECT COUNT(*) FROM employe WHERE id_service = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, idService);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public ObservableList<Employe> lister() {
        return listerTout();
    }
}