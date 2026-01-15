package com.rh.service;

import com.rh.dao.*;
import com.rh.model.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class SalaireService {
    // Utilisation de 'final' pour la sécurité des références
    private final SalaireDAO salaireDAO = new SalaireDAO();
    private final EmployeDAO employeDAO = new EmployeDAO();

    /**
     * NOUVEAUTÉ : Utilisé par le HomeController pour l'affichage du Dashboard
     */
    public double obtenirMasseSalarialeTotale() {
        return salaireDAO.getMasseSalarialeTotale();
    }

    /**
     * Calcule la prime selon les règles métier
     */
    public double calculerPrimeMerite(int empId) {
        if (empId <= 0) return 0;

        Employe emp = employeDAO.getEmployeById(empId);
        if (emp == null) return 0;

        // Règle : 200€ si discipliné + 50€ par projet
        double primeDiscipline = emp.isDiscipline() ? 200.0 : 0.0;

        // On récupère le nombre de projets via le DAO
        int nbProjets = employeDAO.listerProjetsParEmploye(empId).size();
        double primeProjets = nbProjets * 50.0;

        return primeDiscipline + primeProjets;
    }

    public ObservableList<Salaire> chargerTous() {
        // Conversion propre de List vers ObservableList
        return FXCollections.observableArrayList(salaireDAO.listerTout());
    }

    public void enregistrerSalaire(Salaire s) {
        // Sécurité : On n'enregistre pas un salaire négatif ou nul
        if (s != null && s.getSalaireBase() > 0) {
            salaireDAO.ajouter(s);
        }
    }

    public void modifierSalaire(Salaire s) {
        if (s != null && s.getIdSalaire() > 0) {
            salaireDAO.modifier(s);
        }
    }

    public void supprimerSalaire(int id) {
        if (id > 0) {
            salaireDAO.supprimer(id);
        }
    }

    public boolean verifierExistence(int id) {
        return id > 0 && salaireDAO.existeDeja(id);
    }
}