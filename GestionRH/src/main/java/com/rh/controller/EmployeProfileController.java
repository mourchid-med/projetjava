package com.rh.controller;

import com.rh.model.Employe;
import com.rh.model.Projet;
import com.rh.service.EmployeService; // Correction : Import du Service
import com.rh.util.NavigationManager; // Correction : Import du Manager
// Imports iText
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.itextpdf.layout.properties.UnitValue;

import javafx.animation.*;
import javafx.application.Platform;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.io.File;
import java.net.URL;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ResourceBundle;

public class EmployeProfileController implements Initializable {

    @FXML private AnchorPane rootPane;
    @FXML private ImageView imgEmploye;
    @FXML private Label lblNomComplet, lblService, lblEmail, lblTelephone, lblDateNaissance;
    @FXML private Label lblNbProjetsActuels, lblScore, lblDiscipline;
    @FXML private VBox cardPerformance, cardProjets, leftProfileCard;

    @FXML private TableView<Projet> tableProjetsAffectes;
    @FXML private TableColumn<Projet, String> colNomProjet;
    @FXML private TableColumn<Projet, String> colDateDebutProjet;

    private Employe employeSelectionne;

    // CORRECTION 1 : Remplacement du DAO par le Service
    private final EmployeService employeService = new EmployeService();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        colNomProjet.setCellValueFactory(new PropertyValueFactory<>("nomProjet"));
        colDateDebutProjet.setCellValueFactory(new PropertyValueFactory<>("dateDebut"));
        tableProjetsAffectes.setPlaceholder(new Label("Aucun projet historique répertorié."));

        if (rootPane != null) rootPane.setOpacity(0);

        ajouterEffetHover(cardPerformance);
        ajouterEffetHover(cardProjets);
        ajouterEffetHover(leftProfileCard);
    }

    public void setEmploye(Employe employe) {
        this.employeSelectionne = employe;
        if (this.employeSelectionne != null) {
            remplirDonneesUI();
            Platform.runLater(this::animerEntreePage);
        }
    }

    private void remplirDonneesUI() {
        lblNomComplet.setText(employeSelectionne.getNom().toUpperCase() + " " + employeSelectionne.getPrenom());
        lblService.setText("📂 Service : " + (employeSelectionne.getService() != null ? employeSelectionne.getService().getNomService() : "Non Affecté"));
        lblEmail.setText("✉ " + employeSelectionne.getEmail());
        lblTelephone.setText("📞 " + employeSelectionne.getTelephone());

        if (employeSelectionne.getDateNaissance() != null) {
            lblDateNaissance.setText("📅 Né(e) le : " + employeSelectionne.getDateNaissance());
        }

        if (employeSelectionne.getImagePath() != null && !employeSelectionne.getImagePath().isEmpty()) {
            try {
                imgEmploye.setImage(new Image(employeSelectionne.getImagePath(), true));
            } catch (Exception e) {
                System.err.println("Erreur image");
            }
        }

        // Appel au Service pour récupérer les projets
        ObservableList<Projet> projets = employeService.listerProjetsParEmploye(employeSelectionne.getId());
        tableProjetsAffectes.setItems(projets);

        lblNbProjetsActuels.setText(String.valueOf(projets.size()));
        animerCompteurScore(projets.size());
    }

    @FXML
    private void handleExportPDF(ActionEvent event) {
        if (employeSelectionne == null) return;

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Exporter la fiche employé");
        fileChooser.setInitialFileName("Profil_" + employeSelectionne.getNom() + ".pdf");
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF", "*.pdf"));

        File file = fileChooser.showSaveDialog(rootPane.getScene().getWindow());

        if (file != null) {
            // Utilisation du try-with-resources pour sécuriser le fichier
            try (PdfWriter writer = new PdfWriter(file.getAbsolutePath());
                 PdfDocument pdf = new PdfDocument(writer);
                 Document document = new Document(pdf)) {

                document.add(new Paragraph("FICHE DE PERFORMANCE INDIVIDUELLE").setBold().setFontSize(18));
                document.add(new Paragraph("Rapport généré le : " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))));
                document.add(new Paragraph("--------------------------------------------------"));
                document.add(new Paragraph("Identité : " + employeSelectionne.getNom().toUpperCase() + " " + employeSelectionne.getPrenom()));
                document.add(new Paragraph("Service : " + (employeSelectionne.getService() != null ? employeSelectionne.getService().getNomService() : "N/A")));
                document.add(new Paragraph("Discipline : " + (employeSelectionne.isDiscipline() ? "Vierge" : "Sanctionnée")));
                document.add(new Paragraph("\n"));

                document.add(new Paragraph("Historique des Projets :").setBold());
                Table table = new Table(UnitValue.createPercentArray(new float[]{60, 40})).useAllAvailableWidth();
                table.addHeaderCell("Nom du Projet");
                table.addHeaderCell("Date d'affectation");

                for (Projet p : tableProjetsAffectes.getItems()) {
                    table.addCell(p.getNomProjet());
                    table.addCell(p.getDateDebut().toString());
                }
                document.add(table);

                Alert alert = new Alert(Alert.AlertType.INFORMATION, "Fiche PDF générée avec succès !");
                alert.show();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void handleRetourEmployes(ActionEvent event) {
        // CORRECTION 2 : Utilisation du NavigationManager (DRY)
        // On ajoute un petit effet de sortie avant de changer de scène
        FadeTransition ft = new FadeTransition(Duration.millis(200), rootPane);
        ft.setFromValue(1.0);
        ft.setToValue(0.0);
        ft.setOnFinished(e -> {
            NavigationManager.switchScene(event, "/com/rh/view/EmployeView.fxml", "Gestion des Employés");
        });
        ft.play();
    }

    // --- Méthodes d'animation (Conservées) ---
    private void animerCompteurScore(int nbProjets) {
        int scoreFinal = Math.max(0, Math.min((nbProjets * 20) + (employeSelectionne.isDiscipline() ? 10 : -30), 100));
        Timeline timeline = new Timeline();
        for (int i = 0; i <= scoreFinal; i++) {
            final int val = i;
            timeline.getKeyFrames().add(new KeyFrame(Duration.millis(i * 15), e -> lblScore.setText(val + "%")));
        }
        String color = (scoreFinal >= 75) ? "#2ecc71" : (scoreFinal >= 40) ? "#f1c40f" : "#e74c3c";
        cardPerformance.setStyle("-fx-background-color: linear-gradient(to right, " + color + ", derive(" + color + ", -20%)); -fx-background-radius: 15;");
        lblDiscipline.setText(employeSelectionne.isDiscipline() ? "● DISCIPLINE : VIERGE" : "● DISCIPLINE : SANCTION");
        timeline.play();
    }

    private void animerEntreePage() {
        FadeTransition fadeIn = new FadeTransition(Duration.millis(500), rootPane);
        fadeIn.setToValue(1.0);
        fadeIn.play();
    }

    private void ajouterEffetHover(Node node) {
        if (node == null) return;
        node.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), node);
            st.setToX(1.03); st.setToY(1.03); st.play();
        });
        node.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(200), node);
            st.setToX(1.0); st.setToY(1.0); st.play();
        });
    }
}