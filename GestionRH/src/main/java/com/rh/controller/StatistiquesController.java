package com.rh.controller;

import com.rh.model.Projet;
import com.rh.model.Service;
import com.rh.service.*;
import com.rh.util.NavigationManager;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.chart.PieChart;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.util.Duration;

import java.net.URL;
import java.util.ResourceBundle;

public class StatistiquesController implements Initializable {

    @FXML private Label lblTotalEmployes, lblTotalProjets, lblTotalServices;
    @FXML private PieChart chartProjets, chartServices;

    private final EmployeService employeService = new EmployeService();
    private final ProjetService projetService = new ProjetService();
    private final ServiceService serviceService = new ServiceService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        animateNumbers();
        loadProjetChart();
        loadServiceChart();
    }

    // --- DYNAMISME : Animation de compteur (0 vers N) ---
    private void animateNumbers() {
        int finalEmp = employeService.obtenirTotalEmployes();
        int finalProj = projetService.obtenirTotalProjetsActifs();
        int finalServ = serviceService.listerTout().size();

        Timeline timeline = new Timeline();
        // On incrémente les chiffres sur 1 seconde
        for (int i = 0; i <= 100; i++) {
            final double progress = i / 100.0;
            KeyFrame kf = new KeyFrame(Duration.millis(i * 10), e -> {
                lblTotalEmployes.setText(String.valueOf((int) (finalEmp * progress)));
                lblTotalProjets.setText(String.valueOf((int) (finalProj * progress)));
                lblTotalServices.setText(String.valueOf((int) (finalServ * progress)));
            });
            timeline.getKeyFrames().add(kf);
        }
        timeline.play();
    }

    private void loadProjetChart() {
        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        for (Projet p : projetService.listerProjets()) {
            int membres = projetService.listerMembres(p.getId()).size();
            if (membres > 0) data.add(new PieChart.Data(p.getNomProjet(), membres));
        }
        chartProjets.setData(data);
        setupChartInteractivity(chartProjets);
    }

    private void loadServiceChart() {
        ObservableList<PieChart.Data> data = FXCollections.observableArrayList();
        for (Service s : serviceService.listerTout()) {
            int count = employeService.compterParService(s.getId());
            if (count > 0) data.add(new PieChart.Data(s.getNomService(), count));
        }
        chartServices.setData(data);
        setupChartInteractivity(chartServices);
    }

    // --- DYNAMISME : Tooltips et effet de survol sur les graphiques ---
    private void setupChartInteractivity(PieChart chart) {
        for (PieChart.Data data : chart.getData()) {
            Tooltip tooltip = new Tooltip(data.getName() + " : " + (int) data.getPieValue() + " personnes");
            Tooltip.install(data.getNode(), tooltip);

            // Effet d'agrandissement au survol
            data.getNode().setOnMouseEntered(e -> data.getNode().setScaleX(1.05));
            data.getNode().setOnMouseEntered(e -> {
                data.getNode().setScaleX(1.1);
                data.getNode().setScaleY(1.1);
                data.getNode().setStyle("-fx-cursor: hand;");
            });
            data.getNode().setOnMouseExited(e -> {
                data.getNode().setScaleX(1.0);
                data.getNode().setScaleY(1.0);
            });
        }
    }

    @FXML
    private void handleRetourHome(ActionEvent event) {
        NavigationManager.switchScene(event, "/com/rh/view/HomeView.fxml", "Système RH - Accueil");
    }
}