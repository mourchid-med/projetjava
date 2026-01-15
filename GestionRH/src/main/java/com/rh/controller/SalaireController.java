package com.rh.controller;

import com.rh.model.Salaire;
import com.rh.model.Employe;
import com.rh.service.EmployeService;
import com.rh.service.SalaireService;
import com.rh.util.NavigationManager;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.util.Duration;

public class SalaireController {

    @FXML private ComboBox<Employe> comboEmployes;
    @FXML private TextField txtSalaireBase, txtPrime;
    @FXML private TableView<Salaire> tableSalaires;
    @FXML private TableColumn<Salaire, Integer> colIdSal;
    @FXML private TableColumn<Salaire, String> colNomEmp;
    @FXML private TableColumn<Salaire, Double> colBase, colPrime, colTotal;

    private final SalaireService salaireService = new SalaireService();
    private final EmployeService employeService = new EmployeService();

    @FXML
    public void initialize() {
        // 1. Liaison des colonnes (Vérifiez bien les noms des getters dans Salaire.java)
        colIdSal.setCellValueFactory(new PropertyValueFactory<>("idSalaire"));
        colNomEmp.setCellValueFactory(new PropertyValueFactory<>("nomEmploye"));
        colBase.setCellValueFactory(new PropertyValueFactory<>("salaireBase"));
        colPrime.setCellValueFactory(new PropertyValueFactory<>("prime"));
        colTotal.setCellValueFactory(new PropertyValueFactory<>("total"));

        // Formatage monétaire pour la colonne Total
        setupMoneyColumns();

        // 2. Chargement initial
        chargerListeEmployes();
        actualiserTable();

        // 3. DYNAMISME : Calcul de prime automatique lors du choix de l'employé
        comboEmployes.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                double prime = salaireService.calculerPrimeMerite(newVal.getId());
                txtPrime.setText(String.format("%.2f", prime));
                playPulseAnimation(txtPrime); // Petit effet visuel
            }
        });

        // 4. DYNAMISME : Sélection dans le tableau remplit le formulaire
        tableSalaires.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                txtSalaireBase.setText(String.valueOf(newVal.getSalaireBase()));
                txtPrime.setText(String.valueOf(newVal.getPrime()));

                // Sélectionner l'employé correspondant dans la combo
                comboEmployes.getItems().stream()
                        .filter(e -> e.getId() == newVal.getEmployeId())
                        .findFirst()
                        .ifPresent(e -> comboEmployes.getSelectionModel().select(e));
            }
        });
    }

    private void setupMoneyColumns() {
        colTotal.setCellFactory(tc -> new TableCell<>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setText(null);
                else {
                    setText(String.format("%.2f €", item));
                    setStyle("-fx-font-weight: bold; -fx-text-fill: #10B981;"); // Vert moderne
                }
            }
        });
    }

    @FXML
    protected void onAddSalaireClick() {
        try {
            Employe selectedEmp = comboEmployes.getValue();
            if (selectedEmp == null || txtSalaireBase.getText().isEmpty()) {
                afficherAlerte("Données manquantes", "Veuillez remplir tous les champs.", Alert.AlertType.WARNING);
                return;
            }

            if (salaireService.verifierExistence(selectedEmp.getId())) {
                afficherAlerte("Doublon", "Un salaire existe déjà pour cet employé.", Alert.AlertType.ERROR);
                return;
            }

            double base = Double.parseDouble(txtSalaireBase.getText().replace(",", "."));
            double prime = Double.parseDouble(txtPrime.getText().replace(",", "."));

            Salaire s = new Salaire(0, selectedEmp.getId(), selectedEmp.getNom(), base, prime);
            salaireService.enregistrerSalaire(s);

            actualiserTable();
            viderChamps();
            afficherAlerte("Succès", "Fiche de paie générée !", Alert.AlertType.INFORMATION);

        } catch (NumberFormatException e) {
            afficherAlerte("Erreur de saisie", "Le montant du salaire de base est invalide.", Alert.AlertType.ERROR);
        }
    }

    @FXML
    protected void onUpdateClick() {
        Salaire selected = tableSalaires.getSelectionModel().getSelectedItem();
        if (selected != null) {
            try {
                double base = Double.parseDouble(txtSalaireBase.getText().replace(",", "."));
                // On recalcule la prime au cas où les projets de l'employé auraient changé
                double newPrime = salaireService.calculerPrimeMerite(selected.getEmployeId());

                Salaire updated = new Salaire(selected.getIdSalaire(), selected.getEmployeId(), "", base, newPrime);
                salaireService.modifierSalaire(updated);
                actualiserTable();
                afficherAlerte("Mise à jour", "Le salaire a été actualisé.", Alert.AlertType.INFORMATION);
            } catch (Exception e) {
                afficherAlerte("Erreur", "Saisie invalide pour la modification.", Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    protected void onDeleteClick() {
        Salaire selected = tableSalaires.getSelectionModel().getSelectedItem();
        if (selected != null) {
            salaireService.supprimerSalaire(selected.getIdSalaire());
            actualiserTable();
            viderChamps();
        }
    }

    @FXML
    protected void handleRetourHome(ActionEvent event) {
        NavigationManager.switchScene(event, "/com/rh/view/HomeView.fxml", "Système RH - Accueil");
    }

    private void chargerListeEmployes() {
        comboEmployes.setItems(employeService.chargerListe());
        // Rendu personnalisé du nom complet dans la combo
        comboEmployes.setCellFactory(lv -> new ListCell<>() {
            @Override protected void updateItem(Employe item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : item.getNom() + " " + item.getPrenom());
            }
        });
        comboEmployes.setButtonCell(comboEmployes.getCellFactory().call(null));
    }

    private void actualiserTable() {
        tableSalaires.setItems(salaireService.chargerTous());
        // Animation de fondu pour le tableau
        FadeTransition ft = new FadeTransition(Duration.millis(500), tableSalaires);
        ft.setFromValue(0.5); ft.setToValue(1.0); ft.play();
    }

    private void viderChamps() {
        comboEmployes.getSelectionModel().clearSelection();
        txtSalaireBase.clear();
        txtPrime.setText("0.00");
    }

    private void playPulseAnimation(Node node) {
        ScaleTransition st = new ScaleTransition(Duration.millis(200), node);
        st.setToX(1.05); st.setToY(1.05); st.setAutoReverse(true); st.setCycleCount(2);
        st.play();
    }

    private void afficherAlerte(String titre, String msg, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}