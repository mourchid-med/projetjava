package com.rh.controller;

import com.rh.util.NavigationManager; // Import du manager centralisé
import javafx.animation.ScaleTransition;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.event.ActionEvent;
import javafx.util.Duration;
import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Button btnLogin;
    @FXML private VBox loginCard;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        addHoverAnimation(btnLogin, 1.05);
        addHoverAnimation(loginCard, 1.01);
    }

    private void addHoverAnimation(Node node, double scale) {
        if (node != null) {
            node.setOnMouseEntered(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(200), node);
                st.setToX(scale); st.setToY(scale);
                st.play();
            });
            node.setOnMouseExited(e -> {
                ScaleTransition st = new ScaleTransition(Duration.millis(200), node);
                st.setToX(1.0); st.setToY(1.0);
                st.play();
            });
        }
    }

    @FXML
    private void handleLogin(ActionEvent event) {
        String user = txtUsername.getText();
        String pass = txtPassword.getText();

        // Logique de vérification simplifiée
        if ("admin".equals(user) && "admin123".equals(pass)) {

            // --- CORRECTION : UTILISATION DU NAVIGATION MANAGER ---
            // On remplace tout le bloc FXMLLoader/Stage par une seule ligne propre
            NavigationManager.switchScene(event, "/com/rh/view/HomeView.fxml", "Système de Gestion RH - Tableau de Bord");

        } else {
            showError("Identifiants incorrects.");
        }
    }

    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setHeaderText(null);
        alert.setTitle("Erreur de connexion");
        alert.setContentText(message);
        alert.showAndWait();
    }
}