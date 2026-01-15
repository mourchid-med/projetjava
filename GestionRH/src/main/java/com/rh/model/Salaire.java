package com.rh.model;

public class Salaire {
    private int idSalaire;
    private int employeId;
    private String nomEmploye; // AJOUT : Pour la cohérence visuelle dans le tableau
    private double salaireBase;
    private double prime;

    // Constructeur complet (utilisé par le DAO avec jointure SQL)
    public Salaire(int idSalaire, int employeId, String nomEmploye, double salaireBase, double prime) {
        this.idSalaire = idSalaire;
        this.employeId = employeId;
        this.nomEmploye = nomEmploye;
        this.salaireBase = salaireBase;
        this.prime = prime;
    }

    // Getters
    public int getIdSalaire() { return idSalaire; }
    public int getEmployeId() { return employeId; }
    public String getNomEmploye() { return nomEmploye; } // AJOUT
    public double getSalaireBase() { return salaireBase; }
    public double getPrime() { return prime; }

    // Calcul automatique du total
    public double getTotal() {
        return salaireBase + prime;
    }

    // Setters (Optionnels, mais utiles pour les mises à jour)
    public void setNomEmploye(String nomEmploye) { this.nomEmploye = nomEmploye; }
    public void setSalaireBase(double salaireBase) { this.salaireBase = salaireBase; }
    public void setPrime(double prime) { this.prime = prime; }
}