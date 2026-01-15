package com.rh.controller;

import com.rh.service.EmployeService;
import com.rh.service.ProjetService;
import com.rh.service.SalaireService;
import com.rh.util.NavigationManager;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.input.MouseEvent;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public class HomeController {

    @FXML private Label lblTotalEmployes, lblTotalProjets, lblMasseSalariale, lblDate;
    @FXML private Label lblIconTendance, lblPourcentageTendance;
    @FXML private BarChart<String, Number> barChartFinance;

    // CORRECTION 1 : Remplacement des DAO par les Services
    private final EmployeService employeService = new EmployeService();
    private final SalaireService salaireService = new SalaireService();
    private final ProjetService projetService = new ProjetService();

    @FXML
    public void initialize() {
        configurerDateSysteme();
        rafraichirStatsEntreprise();
        chargerGraphiqueFinance();
        lancerAnimationsEntree();
    }

    private void configurerDateSysteme() {
        if (lblDate != null) {
            LocalDate aujourdhui = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy", Locale.FRENCH);
            String dateFormatee = aujourdhui.format(formatter);
            lblDate.setText(dateFormatee.substring(0, 1).toUpperCase() + dateFormatee.substring(1));
        }
    }

    private void rafraichirStatsEntreprise() {
        try {
            // Appel aux services
            int nbEmp = employeService.obtenirTotalEmployes();
            int nbProjets = projetService.obtenirTotalProjetsActifs();
            double masseActuelle = salaireService.obtenirMasseSalarialeTotale();

            lblTotalEmployes.setText(String.valueOf(nbEmp));
            lblTotalProjets.setText(String.valueOf(nbProjets));
            lblMasseSalariale.setText(String.format("%,.2f €", masseActuelle));

            // Calcul de tendance factice pour l'UI (comparaison avec mois précédent fictif)
            calculerTendance(masseActuelle, masseActuelle * 0.95);
        } catch (Exception e) {
            System.err.println("Erreur statistiques : " + e.getMessage());
        }
    }

    private void chargerGraphiqueFinance() {
        try {
            if (barChartFinance == null) return;

            XYChart.Series<String, Number> series = new XYChart.Series<>();
            series.setName("Analyse Financière");

            XYChart.Data<String, Number> dataSalaires = new XYChart.Data<>("Salaires", salaireService.obtenirMasseSalarialeTotale());
            XYChart.Data<String, Number> dataBenefices = new XYChart.Data<>("Bénéfices", projetService.obtenirTotalBenefices());

            series.getData().addAll(dataSalaires, dataBenefices);
            barChartFinance.getData().setAll(series);

            Platform.runLater(() -> {
                if (dataSalaires.getNode() != null) {
                    dataSalaires.getNode().setStyle("-fx-bar-fill: #1a2a6c; -fx-background-radius: 8 8 0 0;");
                }
                if (dataBenefices.getNode() != null) {
                    dataBenefices.getNode().setStyle("-fx-bar-fill: #2ecc71; -fx-background-radius: 8 8 0 0;");
                }
            });
        } catch (Exception e) {
            System.err.println("Erreur graphique : " + e.getMessage());
        }
    }

    // --- CORRECTION 2 : NAVIGATION VIA LE NAVIGATION MANAGER ---

    @FXML
    private void handleLogout(ActionEvent event) {
        // Assure-toi que le chemin commence par / et pointe vers le bon dossier
        // Exemple si Login.fxml est à la racine des ressources :
        NavigationManager.switchScene(event, "/Login.fxml", "Connexion - Système RH");
    }

    @FXML private void goToEmployes(ActionEvent event) {
        NavigationManager.switchScene(event, "/com/rh/view/EmployeView.fxml", "Gestion des Employés");
    }

    @FXML private void goToProjets(ActionEvent event) {
        NavigationManager.switchScene(event, "/com/rh/view/ProjetView.fxml", "Gestion des Projets");
    }

    @FXML private void handleGoToSalaires(ActionEvent event) {
        NavigationManager.switchScene(event, "/com/rh/view/SalaireView.fxml", "Gestion des Salaires");
    }

    @FXML private void goToServices(ActionEvent event) {
        NavigationManager.switchScene(event, "/com/rh/view/ServiceView.fxml", "Gestion des Services");
    }

    @FXML private void goToStats(ActionEvent event) {
        NavigationManager.switchScene(event, "/com/rh/view/StatistiquesView.fxml", "Analyses et Rapports");
    }

    @FXML private void goToEquipements(ActionEvent event) {
        NavigationManager.switchScene(event, "/EquipementView.fxml", "Gestion du Matériel");
    }

    // --- EFFETS VISUELS ET ANIMATIONS ---

    private void calculerTendance(double actuel, double precedent) {
        if (precedent == 0) return;
        double diff = ((actuel - precedent) / precedent) * 100;
        boolean estPositif = diff >= 0;
        lblIconTendance.setText(estPositif ? "▲" : "▼");
        lblIconTendance.setTextFill(Color.web(estPositif ? "#2ecc71" : "#e74c3c"));
        lblPourcentageTendance.setText(String.format("%s%.1f%%", estPositif ? "+" : "", diff));
        lblPourcentageTendance.setTextFill(Color.web(estPositif ? "#2ecc71" : "#e74c3c"));
    }

    private void lancerAnimationsEntree() {
        if (lblTotalEmployes != null && lblTotalEmployes.getParent() != null) {
            Node container = lblTotalEmployes.getParent().getParent().getParent();
            FadeTransition ft = new FadeTransition(Duration.millis(800), container);
            ft.setFromValue(0); ft.setToValue(1);
            ft.play();
        }
    }

    @FXML
    private void handleHoverEntree(MouseEvent event) {
        ScaleTransition st = new ScaleTransition(Duration.millis(200), (Node) event.getSource());
        st.setToX(1.02); st.setToY(1.02);
        st.play();
    }

    @FXML
    private void handleHoverSortie(MouseEvent event) {
        ScaleTransition st = new ScaleTransition(Duration.millis(200), (Node) event.getSource());
        st.setToX(1.0); st.setToY(1.0);
        st.play();
    }

    @FXML
    private void handleExportPDF(ActionEvent event) {
        // Logique FileChooser pour l'exportation globale (facultatif ici)
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter le Rapport");
        fileChooser.showSaveDialog(((Node) event.getSource()).getScene().getWindow());
    }
}