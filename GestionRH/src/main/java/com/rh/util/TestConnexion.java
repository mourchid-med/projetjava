package com.rh.util;

import com.rh.dao.EmployeDAO;
import com.rh.model.Employe;
import java.time.LocalDate;

public class TestConnexion {
    public static void main(String[] args) {
        // CORRECTION : Ajout du 8ème argument (Service -> null)
        // ET du 9ème argument (Discipline -> true/false)
        Employe nouvEmploye = new Employe(
                0,
                "ZIDANE",
                "Zinedine",
                LocalDate.of(1972, 6, 23),
                "0601020304",
                "zidane@email.com",
                "chemin/vers/image.jpg",
                null, // 8ème argument : Service
                true  // 9ème argument : Discipline (Est discipliné)
        );

        // Utilisation du DAO
        EmployeDAO dao = new EmployeDAO();

        try {
            dao.ajouter(nouvEmploye);
            System.out.println("Test terminé ! L'employé " + nouvEmploye.getNom() + " a été ajouté avec succès.");
        } catch (Exception e) {
            System.err.println("Erreur lors de l'insertion : " + e.getMessage());
            e.printStackTrace();
        }
    }
}