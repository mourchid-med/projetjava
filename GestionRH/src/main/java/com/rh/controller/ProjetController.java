package com.rh.controller;

import com.rh.model.Employe;
import com.rh.model.Projet;
import com.rh.service.EmployeService;
import com.rh.service.ProjetService;
import com.rh.util.NavigationManager;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Duration;

import java.net.URL;
import java.util.ResourceBundle;
import java.util.Optional;

public class ProjetController implements Initializable {

    @FXML private ComboBox<Employe> comboEmployes;
    @FXML private ComboBox<Projet> comboProjets;
    @FXML private TextField txtNomProjet, txtBenefice;
    @FXML private TextArea txtDescription;
    @FXML private DatePicker dpDebut;
    @FXML private TableView<Employe> tableMembres;
    @FXML private TableColumn<Employe, String> colNomMembre, colPrenomMembre;
    @FXML private Button btnCreer, btnAffecter, btnSupprimer;

    private final ProjetService projetService = new ProjetService();
    private final EmployeService employeService = new EmployeService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        setupTableColumns();
        refreshCombos();
        applyEntranceAnimation();

        // Liaison dynamique : Mise à jour automatique du tableau des membres
        comboProjets.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                tableMembres.setItems(projetService.listerMembres(newVal.getId()));
                playPulseAnimation(tableMembres); // Petit effet visuel
            }
        });

        // Validation en temps réel : Désactive le bouton si le nom est vide
        btnCreer.disableProperty().bind(txtNomProjet.textProperty().isEmpty());

        // Tooltips pro
        btnCreer.setTooltip(new Tooltip("Lancer un nouveau projet"));
        btnAffecter.setTooltip(new Tooltip("Ajouter l'employé sélectionné au projet"));
    }

    private void setupTableColumns() {
        colNomMembre.setCellValueFactory(new PropertyValueFactory<>("nom"));
        colPrenomMembre.setCellValueFactory(new PropertyValueFactory<>("prenom"));

        // Style moderne pour les lignes du tableau
        tableMembres.setPlaceholder(new Label("Aucun membre affecté à ce projet"));
    }

    private void refreshCombos() {
        comboEmployes.setItems(employeService.chargerListe());
        comboProjets.setItems(projetService.listerProjets());
    }

    // --- ANIMATIONS ---
    private void applyEntranceAnimation() {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), tableMembres);
        fadeIn.setFromValue(0); fadeIn.setToValue(1); fadeIn.play();
    }

    private void playPulseAnimation(Node node) {
        ScaleTransition st = new ScaleTransition(Duration.millis(150), node);
        st.setToX(1.02); st.setToY(1.02);
        st.setAutoReverse(true); st.setCycleCount(2);
        st.play();
    }

    // --- ACTIONS ---
    @FXML
    private void handleCreerProjet() {
        try {
            double benefice = 0.0;
            if (txtBenefice != null && !txtBenefice.getText().isEmpty()) {
                benefice = Double.parseDouble(txtBenefice.getText().replace(",", "."));
            }

            Projet p = new Projet(0, txtNomProjet.getText(), txtDescription.getText(), dpDebut.getValue(), benefice);
            projetService.ajouterProjet(p);

            refreshCombos();
            viderFormulaire();
            playPulseAnimation(comboProjets);

        } catch (NumberFormatException e) {
            afficherAlerte("Erreur de format", "Le bénéfice doit être un nombre.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleAffecter() {
        Employe emp = comboEmployes.getValue();
        Projet proj = comboProjets.getValue();

        if (emp != null && proj != null) {
            projetService.affecterEmploye(emp.getId(), proj.getId());
            tableMembres.setItems(projetService.listerMembres(proj.getId()));
            playPulseAnimation(btnAffecter);
        } else {
            afficherAlerte("Sélection manquante", "Choisissez un employé et un projet.", Alert.AlertType.WARNING);
        }
    }

    @FXML
    private void handleSupprimerProjet() {
        Projet selected = comboProjets.getValue();
        if (selected != null) {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("Confirmation de suppression");
            alert.setHeaderText("Supprimer le projet : " + selected.getNomProjet());
            alert.setContentText("Toutes les affectations seront supprimées.");

            alert.showAndWait().ifPresent(response -> {
                if (response == ButtonType.OK) {
                    projetService.supprimerProjet(selected.getId());
                    refreshCombos();
                    tableMembres.getItems().clear();
                }
            });
        }
    }

    @FXML
    private void handleRetourHome(ActionEvent event) {
        NavigationManager.switchScene(event, "/com/rh/view/HomeView.fxml", "Système RH - Accueil");
    }

    private void viderFormulaire() {
        txtNomProjet.clear();
        txtDescription.clear();
        if(txtBenefice != null) txtBenefice.clear();
        dpDebut.setValue(null);
    }

    private void afficherAlerte(String titre, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}