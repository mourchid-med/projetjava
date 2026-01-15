package com.rh.controller;

import com.rh.model.Employe;
import com.rh.model.Service;
import com.rh.service.EmployeService; // Import du service
import com.rh.service.ServiceService; // Import du service
import com.rh.util.NavigationManager; // Import du manager de navigation
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Circle;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class EmployeController implements Initializable {

    @FXML private TableView<Employe> tableEmployes;
    @FXML private TableColumn<Employe, Integer> colId;
    @FXML private TableColumn<Employe, String> colNom, colPrenom, colTel;
    @FXML private TableColumn<Employe, Service> colService;
    @FXML private TableColumn<Employe, Double> colDossier;
    @FXML private TableColumn<Employe, Boolean> colStatut;

    @FXML private TextField txtNom, txtPrenom, txtEmail, txtTel, txtRecherche;
    @FXML private Label lblCount;
    @FXML private DatePicker dpDate;
    @FXML private ImageView imgEmploye;
    @FXML private ComboBox<Service> comboServices;
    @FXML private CheckBox chkDiscipline;

    // --- CORRECTION 1 : UTILISATION DES SERVICES ---
    private final EmployeService employeService = new EmployeService();
    private final ServiceService serviceService = new ServiceService();

    private final ObservableList<Employe> listePrincipale = FXCollections.observableArrayList();
    private String currentImagePath = "";

    private final String COLOR_PRIMARY = "#3498db";
    private final String COLOR_SUCCESS = "#2ecc71";
    private final String COLOR_WARNING = "#f1c40f";
    private final String COLOR_DANGER  = "#e74c3c";

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        configurerColonnes();
        appliquerStyleImage();
        appliquerStyleTableau();

        if (comboServices != null) {
            // Utilisation du service pour remplir la combo
            comboServices.setItems(serviceService.listerTout());
        }

        actualiserDonneesDepuisBD();
        configurerRechercheDynamique();

        tableEmployes.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) remplirChampsFormulaire(newVal);
        });

        tableEmployes.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2 && tableEmployes.getSelectionModel().getSelectedItem() != null) {
                ouvrirProfilDetaille(tableEmployes.getSelectionModel().getSelectedItem(), event);
            }
        });
    }

    // --- MISE À JOUR VIA LE SERVICE ---
    private void actualiserDonneesDepuisBD() {
        // On utilise la méthode définie dans ton EmployeService
        listePrincipale.setAll(employeService.chargerListe());
        actualiserCompteur(listePrincipale.size());
    }

    @FXML
    private void onAddClick(ActionEvent event) {
        if (validerFormulaire()) {
            Employe newEmp = new Employe(0, txtNom.getText(), txtPrenom.getText(), dpDate.getValue(),
                    txtTel.getText(), txtEmail.getText(), currentImagePath,
                    comboServices.getValue(), chkDiscipline.isSelected());

            // Appel au Service
            employeService.ajouterEmploye(newEmp);

            actualiserDonneesDepuisBD();
            effacerChampsFormulaire();
            afficherAlerte("Succès", "Employé ajouté.");
        }
    }

    @FXML
    private void onUpdateClick(ActionEvent event) {
        Employe selected = tableEmployes.getSelectionModel().getSelectedItem();
        if (selected != null && validerFormulaire()) {
            selected.setNom(txtNom.getText());
            selected.setPrenom(txtPrenom.getText());
            selected.setDateNaissance(dpDate.getValue());
            selected.setTelephone(txtTel.getText());
            selected.setEmail(txtEmail.getText());
            selected.setImagePath(currentImagePath);
            selected.setService(comboServices.getValue());
            selected.setDiscipline(chkDiscipline.isSelected());

            // Appel au Service
            employeService.modifierEmploye(selected);

            actualiserDonneesDepuisBD();
            tableEmployes.refresh();
            afficherAlerte("Succès", "Modifications enregistrées.");
        }
    }

    @FXML
    private void onDeleteClick(ActionEvent event) {
        Employe selected = tableEmployes.getSelectionModel().getSelectedItem();
        if (selected != null) {
            Alert confirm = new Alert(Alert.AlertType.CONFIRMATION, "Supprimer cet employé ?", ButtonType.YES, ButtonType.NO);
            confirm.showAndWait().ifPresent(response -> {
                if (response == ButtonType.YES) {
                    // Appel au Service
                    employeService.supprimerEmploye(selected.getId());
                    actualiserDonneesDepuisBD();
                    effacerChampsFormulaire();
                }
            });
        }
    }

    // --- CORRECTION 2 : NAVIGATION CENTRALISÉE ---
    @FXML
    private void handleRetourHome(ActionEvent event) {
        // Utilisation du NavigationManager pour éviter de répéter le code de fenêtre
        NavigationManager.switchScene(event, "/com/rh/view/HomeView.fxml", "Système RH - Accueil");
    }

    // --- MÉTHODES PRIVÉES (Restent identiques pour la logique UI) ---

    private void appliquerStyleImage() {
        double radius = Math.min(imgEmploye.getFitWidth(), imgEmploye.getFitHeight()) / 2;
        Circle clip = new Circle(radius, radius, radius);
        imgEmploye.setClip(clip);
    }

    private void mettreAJourImage(String path) {
        if (path != null && !path.isEmpty()) {
            try {
                Image img = new Image(path, true);
                img.progressProperty().addListener((obs, oldProgress, newProgress) -> {
                    if (newProgress.doubleValue() == 1.0) {
                        double w = img.getWidth();
                        double h = img.getHeight();
                        double side = Math.min(w, h);
                        double x = (w - side) / 2;
                        double y = (h - side) / 2;
                        imgEmploye.setViewport(new Rectangle2D(x, y, side, side));
                        imgEmploye.setImage(img);
                    }
                });
            } catch (Exception ex) {
                imgEmploye.setImage(null);
            }
        } else {
            imgEmploye.setImage(null);
            imgEmploye.setViewport(null);
        }
    }

    private void appliquerStyleTableau() {
        tableEmployes.setRowFactory(tv -> {
            TableRow<Employe> row = new TableRow<>();
            row.setOnMouseEntered(event -> { if (!row.isEmpty()) row.setStyle("-fx-background-color: #f1f7fd; -fx-cursor: hand;"); });
            row.setOnMouseExited(event -> { if (!row.isEmpty()) row.setStyle(""); });
            return row;
        });
    }

    private void configurerColonnes() {
        if (colId != null) colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        if (colNom != null) colNom.setCellValueFactory(new PropertyValueFactory<>("nom"));
        if (colPrenom != null) colPrenom.setCellValueFactory(new PropertyValueFactory<>("prenom"));
        if (colTel != null) colTel.setCellValueFactory(new PropertyValueFactory<>("telephone"));

        if (colService != null) {
            colService.setCellValueFactory(new PropertyValueFactory<>("service"));
            colService.setCellFactory(column -> new TableCell<>() {
                @Override
                protected void updateItem(Service item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || item == null) {
                        setText(null);
                    } else {
                        setText(item.getNomService());
                        setStyle("-fx-font-weight: bold; -fx-text-fill: " + COLOR_PRIMARY + ";");
                    }
                }
            });
        }

        if (colDossier != null) {
            colDossier.setCellFactory(column -> new TableCell<>() {
                private final ProgressBar pb = new ProgressBar();
                @Override
                protected void updateItem(Double item, boolean empty) {
                    super.updateItem(item, empty);
                    if (empty || getTableRow() == null || getTableRow().getItem() == null) {
                        setGraphic(null);
                    } else {
                        double score = calculerCompletude(getTableRow().getItem());
                        pb.setProgress(score);
                        pb.setPrefWidth(100);
                        String colorStyle = (score < 0.4) ? COLOR_DANGER : (score < 0.9 ? COLOR_WARNING : COLOR_SUCCESS);
                        pb.setStyle("-fx-accent: " + colorStyle + ";");
                        setGraphic(pb);
                        setAlignment(Pos.CENTER);
                    }
                }
            });
        }

        if (colStatut != null) {
            colStatut.setCellValueFactory(new PropertyValueFactory<>("discipline"));
            colStatut.setCellFactory(column -> new TableCell<>() {
                @Override
                protected void updateItem(Boolean isVierge, boolean empty) {
                    super.updateItem(isVierge, empty);
                    if (empty || isVierge == null) {
                        setGraphic(null);
                    } else {
                        Label badge = new Label(isVierge ? "● VIERGE" : "● SANCTION");
                        String bgColor = isVierge ? "#eafaf1" : "#fdf2f2";
                        String txtColor = isVierge ? COLOR_SUCCESS : COLOR_DANGER;
                        badge.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: " + txtColor +
                                "; -fx-padding: 4 10; -fx-background-radius: 12; -fx-font-weight: bold;");
                        setGraphic(badge);
                        setAlignment(Pos.CENTER);
                    }
                }
            });
        }
    }

    private double calculerCompletude(Employe e) {
        double score = 0.0;
        if (e.getEmail() != null && !e.getEmail().isEmpty()) score += 0.34;
        if (e.getTelephone() != null && !e.getTelephone().isEmpty()) score += 0.33;
        if (e.getImagePath() != null && !e.getImagePath().isEmpty()) score += 0.33;
        return score;
    }

    @FXML
    private void handleLoadImage(ActionEvent event) {
        FileChooser fc = new FileChooser();
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("Images", "*.png", "*.jpg", "*.jpeg"));
        File file = fc.showOpenDialog(null);
        if (file != null) {
            currentImagePath = file.toURI().toString();
            mettreAJourImage(currentImagePath);
        }
    }

    private void configurerRechercheDynamique() {
        FilteredList<Employe> filteredData = new FilteredList<>(listePrincipale, p -> true);
        txtRecherche.textProperty().addListener((obs, old, newValue) -> {
            filteredData.setPredicate(emp -> {
                if (newValue == null || newValue.isEmpty()) return true;
                String lowerFilter = newValue.toLowerCase();
                boolean matches = emp.getNom().toLowerCase().contains(lowerFilter) ||
                        emp.getPrenom().toLowerCase().contains(lowerFilter);
                if (emp.getService() != null) {
                    matches = matches || emp.getService().getNomService().toLowerCase().contains(lowerFilter);
                }
                return matches;
            });
            actualiserCompteur(filteredData.size());
        });
        SortedList<Employe> sortedData = new SortedList<>(filteredData);
        sortedData.comparatorProperty().bind(tableEmployes.comparatorProperty());
        tableEmployes.setItems(sortedData);
    }

    private void remplirChampsFormulaire(Employe e) {
        txtNom.setText(e.getNom());
        txtPrenom.setText(e.getPrenom());
        txtEmail.setText(e.getEmail());
        txtTel.setText(e.getTelephone());
        dpDate.setValue(e.getDateNaissance());
        comboServices.setValue(e.getService());
        chkDiscipline.setSelected(e.isDiscipline());
        currentImagePath = e.getImagePath();
        mettreAJourImage(currentImagePath);
    }

    @FXML
    private void effacerChampsFormulaire() {
        txtNom.clear(); txtPrenom.clear(); txtEmail.clear(); txtTel.clear();
        dpDate.setValue(null); comboServices.setValue(null);
        chkDiscipline.setSelected(true);
        mettreAJourImage("");
        currentImagePath = "";
        tableEmployes.getSelectionModel().clearSelection();
    }

    private boolean validerFormulaire() {
        if (txtNom.getText().isEmpty() || txtPrenom.getText().isEmpty()) {
            afficherAlerte("Attention", "Veuillez saisir le nom et le prénom.");
            return false;
        }
        return true;
    }

    private void actualiserCompteur(int count) {
        if (lblCount != null) {
            lblCount.setText(count + (count > 1 ? " Employés enregistrés" : " Employé enregistré"));
        }
    }

    private void ouvrirProfilDetaille(Employe e, MouseEvent event) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/rh/view/EmployeProfileView.fxml"));
            Parent root = loader.load();
            EmployeProfileController controller = loader.getController();
            controller.setEmploye(e);
            Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
            stage.setScene(new Scene(root));
            stage.show();
        } catch (IOException ex) {
            ex.printStackTrace();
            afficherAlerte("Erreur", "Ouverture du profil impossible.");
        }
    }

    private void afficherAlerte(String titre, String msg) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(titre);
        alert.setHeaderText(null);
        alert.setContentText(msg);
        alert.showAndWait();
    }
}