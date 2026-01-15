package com.rh;

import com.rh.util.NavigationManager;
import javafx.application.Application;
import javafx.stage.Stage;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) {
        // On appelle simplement notre utilitaire externe
        NavigationManager.openScene(stage, "/Login.fxml", "Système RH - Connexion");
    }

    public static void main(String[] args) {
        launch();
    }
}