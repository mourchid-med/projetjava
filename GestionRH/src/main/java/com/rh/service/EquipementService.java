package com.rh.service;

import com.rh.dao.EquipementDAO;
import com.rh.model.Equipement;
import javafx.collections.ObservableList;

public class EquipementService {

    private final EquipementDAO equipementDAO = new EquipementDAO();

    /**
     * Utilise getAllEquipements() du DAO
     */
    public ObservableList<Equipement> listerTout() {
        return equipementDAO.getAllEquipements();
    }

    /**
     * Utilise addEquipement() du DAO
     */
    public void ajouterEquipement(Equipement eq) {
        // Logique métier : on vérifie que le nom n'est pas vide avant d'envoyer au DAO
        if (eq.getNomMateriel() != null && !eq.getNomMateriel().isEmpty()) {
            equipementDAO.addEquipement(eq);
        }
    }

    /**
     * Utilise deleteEquipement() du DAO
     */
    public void supprimerEquipement(int id) {
        if (id > 0) {
            equipementDAO.deleteEquipement(id);
        }
    }

    /**
     * Utilise updateEquipement() du DAO
     */
    public void modifierEquipement(Equipement eq) {
        if (eq != null && eq.getId() > 0) {
            equipementDAO.updateEquipement(eq);
        }
    }
}