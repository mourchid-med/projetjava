package com.rh.controller;
import com.itextpdf.layout.element.Cell;
import com.rh.model.Equipement;
import com.rh.service.EquipementService;
import com.rh.util.NavigationManager;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;
import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class EquipementController {

    @FXML private TextField txtNom, txtRecherche;
    @FXML private ComboBox<String> comboType, comboEtat;
    @FXML private TableView<Equipement> tableEquipements;
    @FXML private TableColumn<Equipement, Integer> colId;
    @FXML private TableColumn<Equipement, String> colNom, colType, colEtat;
    @FXML private Button btnAdd, btnUpdate, btnDelete; // Ajoutés pour le contrôle dynamique

    private final EquipementService equipementService = new EquipementService();
    private final ObservableList<Equipement> masterData = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        configureUI();
        setupTableColumns();
        setupSearchLogic();
        refreshTable();
        applyEntranceAnimations();

        // 1. Liaison dynamique : Le formulaire réagit à la sélection
        tableEquipements.getSelectionModel().selectedItemProperty().addListener((obs, oldSelection, newSelection) -> {
            if (newSelection != null) {
                populateForm(newSelection);
                animateNode(btnAdd, 0.95); // Petit effet visuel lors du changement
            }
        });

        // 2. Validation en temps réel : Désactive l'ajout si le nom est vide
        btnAdd.disableProperty().bind(txtNom.textProperty().isEmpty().or(comboType.valueProperty().isNull()));
    }

    private void configureUI() {
        comboType.setItems(FXCollections.observableArrayList("Ordinateur", "Écran", "Téléphone", "Imprimante", "Accessoire"));
        comboEtat.setItems(FXCollections.observableArrayList("Neuf", "Bon état", "En réparation", "Hors service"));

        // Tooltips (Infobulles) pour l'aspect pro
        btnAdd.setTooltip(new Tooltip("Ajouter un nouvel équipement à l'inventaire"));
        txtRecherche.setTooltip(new Tooltip("Recherche rapide par nom ou catégorie"));
    }

    private void setupTableColumns() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colNom.setCellValueFactory(new PropertyValueFactory<>("nomMateriel"));
        colType.setCellValueFactory(new PropertyValueFactory<>("type"));
        colEtat.setCellValueFactory(new PropertyValueFactory<>("etat"));

        // Rendu personnalisé pour la colonne État (Couleurs dynamiques)
        colEtat.setCellFactory(column -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if (item.equals("Hors service") || item.equals("Abîmé")) {
                        setStyle("-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    } else if (item.equals("Neuf") || item.equals("Bon état")) {
                        setStyle("-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    }
                }
            }
        });
    }

    private void setupSearchLogic() {
        FilteredList<Equipement> filteredData = new FilteredList<>(masterData, p -> true);
        txtRecherche.textProperty().addListener((obs, oldVal, newVal) -> {
            filteredData.setPredicate(eq -> {
                if (newVal == null || newVal.isEmpty()) return true;
                String lowerFilter = newVal.toLowerCase();
                return eq.getNomMateriel().toLowerCase().contains(lowerFilter) ||
                        eq.getType().toLowerCase().contains(lowerFilter);
            });
        });
        SortedList<Equipement> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableEquipements.comparatorProperty());
        tableEquipements.setItems(sortedData);
    }

    private void populateForm(Equipement eq) {
        txtNom.setText(eq.getNomMateriel());
        comboType.setValue(eq.getType());
        comboEtat.setValue(eq.getEtat());
    }

    // --- ANIMATIONS ---
    private void applyEntranceAnimations() {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(1000), tableEquipements);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        fadeIn.play();
    }

    private void animateNode(Node node, double scale) {
        ScaleTransition st = new ScaleTransition(Duration.millis(100), node);
        st.setToX(scale); st.setToY(scale);
        st.setAutoReverse(true); st.setCycleCount(2);
        st.play();
    }

    // --- ACTIONS ---
    @FXML
    private void handleAddEquipement() {
        Equipement eq = new Equipement(0, txtNom.getText(), comboType.getValue(), comboEtat.getValue(), 0);
        equipementService.ajouterEquipement(eq);
        refreshTable();
        clearFields();
        animateNode(tableEquipements, 1.01);
    }

    @FXML
    private void handleUpdateEquipement() {
        Equipement selected = tableEquipements.getSelectionModel().getSelectedItem();
        if (selected != null) {
            selected.setNomMateriel(txtNom.getText());
            selected.setType(comboType.getValue());
            selected.setEtat(comboEtat.getValue());
            equipementService.modifierEquipement(selected);
            refreshTable();
            clearFields();
        }
    }

    @FXML
    private void handleDeleteEquipement() {
        Equipement selected = tableEquipements.getSelectionModel().getSelectedItem();
        if (selected != null) {
            // Confirmation moderne
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer " + selected.getNomMateriel() + " ?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    equipementService.supprimerEquipement(selected.getId());
                    refreshTable();
                    clearFields();
                }
            });
        }
    }

    @FXML
    private void handleExportPDF() {
        // 1. Récupérer les données actuellement affichées (prend en compte le filtrage de recherche)
        ObservableList<Equipement> itemsToExport = tableEquipements.getItems();

        if (itemsToExport.isEmpty()) {
            showAlert("Attention", "Le tableau est vide, aucune donnée à exporter.", Alert.AlertType.WARNING);
            return;
        }

        // 2. Configurer le sélecteur de fichier
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Enregistrer le rapport d'inventaire");
        fileChooser.setInitialFileName("Rapport_Inventaire_RH_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmm")) + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers PDF", "*.pdf"));

        File file = fileChooser.showSaveDialog(tableEquipements.getScene().getWindow());

        if (file != null) {
            try (PdfWriter writer = new PdfWriter(file.getAbsolutePath());
                 PdfDocument pdf = new PdfDocument(writer);
                 Document document = new Document(pdf)) {

                // --- ENTÊTE DU DOCUMENT ---
                document.add(new Paragraph("INVENTAIRE DU MATÉRIEL RH")
                        .setBold().setFontSize(20)
                        .setTextAlignment(com.itextpdf.layout.properties.TextAlignment.CENTER));

                String dateGen = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy 'à' HH:mm"));
                document.add(new Paragraph("Rapport généré le : " + dateGen)
                        .setItalic().setFontSize(10)
                        .setMarginBottom(20));

                // --- CRÉATION DU TABLEAU PDF ---
                // On définit les largeurs relatives des colonnes (10% ID, 40% Nom, 25% Type, 25% État)
                Table table = new Table(UnitValue.createPercentArray(new float[]{10, 40, 25, 25})).useAllAvailableWidth();

                // Style de l'en-tête du tableau
                table.addHeaderCell(new Cell().add(new Paragraph("ID").setBold()).setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY));
                table.addHeaderCell(new Cell().add(new Paragraph("Nom Matériel").setBold()).setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY));
                table.addHeaderCell(new Cell().add(new Paragraph("Catégorie").setBold()).setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY));
                table.addHeaderCell(new Cell().add(new Paragraph("État").setBold()).setBackgroundColor(com.itextpdf.kernel.colors.ColorConstants.LIGHT_GRAY));

                // --- REMPLISSAGE DES DONNÉES ---
                for (Equipement eq : itemsToExport) {
                    table.addCell(new Paragraph(String.valueOf(eq.getId())));
                    table.addCell(new Paragraph(eq.getNomMateriel()));
                    table.addCell(new Paragraph(eq.getType()));
                    table.addCell(new Paragraph(eq.getEtat()));
                }

                document.add(table);

                // Pied de page simple
                document.add(new Paragraph("\nNombre total d'articles : " + itemsToExport.size())
                        .setFontSize(10).setBold());

                showAlert("Succès", "Le rapport PDF a été créé avec succès !", Alert.AlertType.INFORMATION);

            } catch (Exception e) {
                e.printStackTrace();
                showAlert("Erreur", "Une erreur est survenue lors de la génération du PDF : " + e.getMessage(), Alert.AlertType.ERROR);
            }
        }
    }

    @FXML
    private void handleRetourHome(ActionEvent event) {
        NavigationManager.switchScene(event, "/com/rh/view/HomeView.fxml", "Système RH - Accueil");
    }

    private void refreshTable() {
        masterData.setAll(equipementService.listerTout());
    }

    private void clearFields() {
        txtNom.clear();
        comboType.setValue(null);
        comboEtat.setValue(null);
        tableEquipements.getSelectionModel().clearSelection();
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.show(); // Utilisation de .show() pour ne pas bloquer l'interface si possible
    }
}