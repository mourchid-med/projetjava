module org.example {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics; // <--- INDISPENSABLE pour Region, Stage, Scene, etc.
    requires java.sql;
    requires mysql.connector.j;

    // Modules pour iText PDF
    requires kernel;
    requires layout;
    requires io;

    // Autorise JavaFX à injecter les composants @FXML dans vos contrôleurs
    opens com.rh.controller to javafx.fxml;

    // Indispensable pour que la TableView puisse lire les propriétés des objets (ex: Projet, Employe)
    opens com.rh.model to javafx.base;

    // Si vos fichiers FXML sont dans un package spécifique, ouvrez-le aussi
    // opens com.rh.view to javafx.fxml;

    exports com.rh;
    exports com.rh.model;
    exports com.rh.dao;
    exports com.rh.controller; // Exposez aussi le contrôleur si nécessaire
}