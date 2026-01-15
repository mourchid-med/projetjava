package com.rh.service;

import com.rh.dao.ServiceDAO;
import com.rh.model.Service;
import javafx.collections.ObservableList;

public class ServiceService {

    private final ServiceDAO serviceDAO = new ServiceDAO();

    /**
     * Récupère la liste de tous les services (Départements)
     * On utilise listerTout() ou listerServices() du DAO
     */
    public ObservableList<Service> listerTout() {
        return serviceDAO.listerTout();
    }

    /**
     * Ajoute un nouveau service via le DAO
     */
    public void ajouterService(Service s) {
        // Logique métier : On vérifie que le nom du service n'est pas vide
        if (s != null && s.getNomService() != null && !s.getNomService().isEmpty()) {
            serviceDAO.ajouterService(s);
        }
    }

    /**
     * Note : Si tu as besoin d'une méthode supprimer,
     * il faudra l'ajouter dans ton DAO d'abord.
     */
}