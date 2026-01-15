package com.rh.model;

import java.time.LocalDate;

public class Projet {
    private int id;
    private String nomProjet;
    private String description;
    private LocalDate dateDebut;
    private double benefice; // Nouveau champ

    // Constructeur mis à jour
    public Projet(int id, String nomProjet, String description, LocalDate dateDebut, double benefice) {
        this.id = id;
        this.nomProjet = nomProjet;
        this.description = description;
        this.dateDebut = dateDebut;
        this.benefice = benefice;
    }

    public int getId() { return id; }
    public String getNomProjet() { return nomProjet; }
    public String getDescription() { return description; }
    public LocalDate getDateDebut() { return dateDebut; }
    public double getBenefice() { return benefice; } // Getter pour le bénéfice

    @Override
    public String toString() {
        return nomProjet;
    }
}