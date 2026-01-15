package com.rh.model;

import java.time.LocalDate;

public class Employe {
    private int id;
    private String nom;
    private String prenom;
    private LocalDate dateNaissance;
    private String telephone;
    private String email;
    private String imagePath;
    private Service service;
    // Nouvel attribut pour la discipline
    private boolean isDiscipline;

    // Constructeur complet mis à jour (9 arguments désormais)
    public Employe(int id, String nom, String prenom, LocalDate dateNaissance,
                   String telephone, String email, String imagePath,
                   Service service, boolean isDiscipline) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        this.telephone = telephone;
        this.email = email;
        this.imagePath = imagePath;
        this.service = service;
        this.isDiscipline = isDiscipline;
    }

    // Getters
    public int getId() { return id; }
    public String getNom() { return nom; }
    public String getPrenom() { return prenom; }
    public LocalDate getDateNaissance() { return dateNaissance; }
    public String getTelephone() { return telephone; }
    public String getEmail() { return email; }
    public String getImagePath() { return imagePath; }
    public Service getService() { return service; }
    public boolean isDiscipline() { return isDiscipline; }

    // Setters
    public void setId(int id) { this.id = id; }
    public void setNom(String nom) { this.nom = nom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }
    public void setDateNaissance(LocalDate dateNaissance) { this.dateNaissance = dateNaissance; }
    public void setTelephone(String telephone) { this.telephone = telephone; }
    public void setEmail(String email) { this.email = email; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    public void setService(Service service) { this.service = service; }
    public void setDiscipline(boolean discipline) { isDiscipline = discipline; }

    @Override
    public String toString() {
        // Retourne le nom complet (très utile pour les ComboBox de sélection)
        return nom + " " + prenom;
    }
}