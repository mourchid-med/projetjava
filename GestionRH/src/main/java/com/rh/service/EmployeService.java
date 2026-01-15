package com.rh.service;

import com.rh.dao.EmployeDAO;
import com.rh.model.Employe;
import com.rh.model.Projet;
import javafx.collections.ObservableList;

public class EmployeService {

    private final EmployeDAO employeDAO = new EmployeDAO();

    /**
     * Utilisé par le HomeController pour les statistiques globales
     */
    public int obtenirTotalEmployes() {
        return employeDAO.getNombreEmployes();
    }

    /**
     * NOUVEAUTÉ : Utilisé par StatistiquesController pour le PieChart des services
     */
    public int compterParService(int serviceId) {
        if (serviceId > 0) {
            return employeDAO.getNombreEmployesParService(serviceId);
        }
        return 0;
    }

    public void ajouterEmploye(Employe emp) {
        if (emp != null && !emp.getNom().isEmpty()) {
            employeDAO.ajouter(emp);
        }
    }

    public ObservableList<Employe> chargerListe() {
        return employeDAO.listerTout();
    }

    public void modifierEmploye(Employe emp) {
        if (emp != null && emp.getId() > 0) {
            employeDAO.update(emp);
        }
    }

    public void supprimerEmploye(int id) {
        if (id > 0) {
            employeDAO.delete(id);
        }
    }

    public Employe getEmployeById(int id) {
        return (id > 0) ? employeDAO.getEmployeById(id) : null;
    }

    /**
     * Récupère les projets associés à un employé spécifique (Profil/Détails)
     */
    public ObservableList<Projet> listerProjetsParEmploye(int idEmploye) {
        if (idEmploye > 0) {
            return employeDAO.listerProjetsParEmploye(idEmploye);
        }
        return null;
    }
}