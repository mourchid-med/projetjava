package com.rh.model;

public class Service {
    private int id;
    private String nomService;
    private String description;

    // Constructeur complet
    public Service(int id, String nomService, String description) {
        this.id = id;
        this.nomService = nomService;
        this.description = description;
    }

    // Getters
    public int getId() { return id; }
    public String getNomService() { return nomService; }
    public String getDescription() { return description; }

    // Setters (Ajoutés pour permettre les mises à jour)
    public void setId(int id) { this.id = id; }
    public void setNomService(String nomService) { this.nomService = nomService; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return nomService; // Crucial pour l'affichage propre dans les ComboBox
    }

}