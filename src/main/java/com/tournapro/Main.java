package com.tournapro;

import com.tournapro.persistance.HibernateUtil;
import com.tournapro.services.ParametresService;
import com.tournapro.taches.ExecuteurTaches;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

/**
 * Point d'entrée de l'application TournaPro.
 * Charge le cadre principal (menu latéral) puis la feuille de style.
 */
public class Main extends Application {

    @Override
    public void start(Stage fenetre) throws Exception {
        Parent racine = FXMLLoader.load(getClass().getResource("/fxml/Accueil.fxml"));
        Scene scene = new Scene(racine, 1280, 800);
        scene.getStylesheets().add(getClass().getResource("/css/tournapro.css").toExternalForm());
        new ParametresService().appliquerTheme(scene);

        fenetre.setTitle("TournaPro");
        fenetre.setMinWidth(1100);
        fenetre.setMinHeight(700);
        fenetre.setScene(scene);
        fenetre.show();
    }

    /** Libère les threads et la connexion Hibernate à la fermeture. */
    @Override
    public void stop() {
        ExecuteurTaches.arreter();
        HibernateUtil.fermer();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
