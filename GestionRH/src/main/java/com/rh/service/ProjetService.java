package com.rh.service;

import com.rh.dao.ProjetDAO;
import com.rh.model.Projet;
import com.rh.model.Employe;
import javafx.collections.ObservableList;

public class ProjetService {
    private final ProjetDAO projetDAO = new ProjetDAO();

    public ObservableList<Projet> listerProjets() {
        return projetDAO.listerProjets();
    }

    public void ajouterProjet(Projet p) {
        // Le service pourrait vérifier ici si le nom du projet est unique
        projetDAO.ajouterProjet(p);
    }

    public void supprimerProjet(int id) {
        projetDAO.supprimerProjet(id);
    }

    public void affecterEmploye(int idEmp, int idProj) {
        projetDAO.affecterEmploye(idEmp, idProj);
    }

    public ObservableList<Employe> listerMembres(int idProjet) {
        return projetDAO.listerEmployesParProjet(idProjet);
    }
    public int obtenirTotalProjetsActifs() {
        // Appelle la méthode correspondante dans ton ProjetDAO
        return projetDAO.getTotalProjetsActifs();
    }

    public double obtenirTotalBenefices() {
        // Appelle la méthode correspondante dans ton ProjetDAO
        return projetDAO.getTotalBenefices();
    }
}