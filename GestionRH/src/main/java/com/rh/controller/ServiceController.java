package com.rh.controller;

import com.rh.model.Service;
import com.rh.service.ServiceService;
import com.rh.util.NavigationManager;
import javafx.animation.FadeTransition;
import javafx.animation.TranslateTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Duration;

import java.net.URL;
import java.util.ResourceBundle;

public class ServiceController implements Initializable {

    @FXML private TextField txtNomService;
    @FXML private TextArea txtDescription;
    @FXML private TableView<Service> tableServices;
    @FXML private TableColumn<Service, String> colNom, colDescription;
    @FXML private Button btnAjouter;

    private final ServiceService serviceService = new ServiceService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // Configuration des colonnes
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomService"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));

        // DYNAMISME : Désactiver le bouton si le nom est vide
        btnAjouter.disableProperty().bind(txtNomService.textProperty().isEmpty());

        rafraichirTableau();

        // Animation d'entrée
        animateTable();
    }

    private void animateTable() {
        FadeTransition ft = new FadeTransition(Duration.millis(800), tableServices);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    @FXML
    private void handleRetourHome(ActionEvent event) {
        NavigationManager.switchScene(event, "/com/rh/view/HomeView.fxml", "Système RH - Accueil");
    }

    private void rafraichirTableau() {
        tableServices.setItems(serviceService.listerTout());
    }

    @FXML
    private void handleAjouterService() {
        Service s = new Service(0, txtNomService.getText(), txtDescription.getText());
        serviceService.ajouterService(s);

        txtNomService.clear();
        txtDescription.clear();
        rafraichirTableau();

        // Animation de succès sur le tableau
        TranslateTransition tt = new TranslateTransition(Duration.millis(100), tableServices);
        tt.setByY(-5);
        tt.setAutoReverse(true);
        tt.setCycleCount(2);
        tt.play();
    }

    @FXML
    private void handleSupprimerService() {
        Service selected = tableServices.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // serviceService.supprimerService(selected.getId());
            rafraichirTableau();
        } else {
            Alert alert = new Alert(Alert.AlertType.WARNING, "Veuillez sélectionner un service dans la liste.");
            alert.setHeaderText(null);
            alert.showAndWait();
        }
    }
}