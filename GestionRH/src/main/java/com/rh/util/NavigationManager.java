package com.rh.util;

import javafx.animation.FadeTransition;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.event.ActionEvent;
import javafx.scene.Node;
import javafx.util.Duration;
import java.io.IOException;

public class NavigationManager {

    public static void openScene(Stage stage, String fxmlPath, String title) {
        try {
            // 1. On mémorise la taille actuelle AVANT le changement
            double currentWidth = stage.getWidth();
            double currentHeight = stage.getHeight();

            FXMLLoader fxmlLoader = new FXMLLoader(NavigationManager.class.getResource(fxmlPath));
            Parent root = fxmlLoader.load();

            applyFadeInAnimation(root);

            // 2. On crée la nouvelle scène
            // Si c'est le premier lancement, on utilise 1000x650
            // Sinon, on force la taille actuelle pour que la fenêtre ne bouge pas
            Scene scene;
            if (Double.isNaN(currentWidth) || currentWidth <= 0) {
                scene = new Scene(root, 1000, 650);
            } else {
                scene = new Scene(root, currentWidth, currentHeight);
            }

            stage.setTitle(title);
            stage.setScene(scene);

            // --- LA SOLUTION POUR GARDER LE BOUTON D'AGRANDISSEMENT ---
            stage.setResizable(true); // Le bouton agrandir reste présent

            // On fixe les limites pour ne pas que l'interface "casse" si on réduit trop
            stage.setMinWidth(1000);
            stage.setMinHeight(650);
            // ---------------------------------------------------------

            stage.show();
        } catch (IOException e) {
            System.err.println("Erreur de navigation : " + e.getMessage());
        }
    }

    public static void switchScene(ActionEvent event, String fxmlPath, String title) {
        Stage stage = (Stage) ((Node) event.getSource()).getScene().getWindow();
        openScene(stage, fxmlPath, title);
    }

    private static void applyFadeInAnimation(Parent root) {
        FadeTransition fade = new FadeTransition(Duration.millis(500), root);
        fade.setFromValue(0.0);
        fade.setToValue(1.0);
        fade.play();
    }
}