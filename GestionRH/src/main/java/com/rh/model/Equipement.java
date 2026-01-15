package com.rh.model;

public class Equipement {
    private int id;
    private String nomMateriel;
    private String type;
    private String etat;
    private int idEmploye;

    public Equipement() {}

    public Equipement(int id, String nomMateriel, String type, String etat, int idEmploye) {
        this.id = id;
        this.nomMateriel = nomMateriel;
        this.type = type;
        this.etat = etat;
        this.idEmploye = idEmploye;
    }

    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNomMateriel() { return nomMateriel; }
    public void setNomMateriel(String nomMateriel) { this.nomMateriel = nomMateriel; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getEtat() { return etat; }
    public void setEtat(String etat) { this.etat = etat; }
    public int getIdEmploye() { return idEmploye; }
    public void setIdEmploye(int idEmploye) { this.idEmploye = idEmploye; }
}