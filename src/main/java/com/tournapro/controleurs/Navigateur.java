package com.tournapro.controleurs;

import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.util.function.Consumer;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Navigation entre les pages de l'application.
 *
 * <p>Les pages du menu s'affichent avec {@link #aller(String)}. Les pages de détail
 * (fiche d'un tournoi, formulaire...) s'ouvrent avec {@link #ouvrir}, qui transmet
 * des données au contrôleur de la page avant son affichage.
 */
public final class Navigateur {

    private static final Logger JOURNAL = Logger.getLogger(Navigateur.class.getName());

    private static StackPane zone;
    private static Consumer<String> selectionMenu = cle -> { };

    private Navigateur() {
    }

    /** Appelé une fois par le cadre principal. */
    static void attacher(StackPane zoneCentrale, Consumer<String> selection) {
        zone = zoneCentrale;
        selectionMenu = selection;
    }

    /** Affiche une page du menu (ex. « tournois », « matchs »). */
    public static void aller(String cleMenu) {
        selectionMenu.accept(cleMenu);
        afficher(charger(chemin(cleMenu)));
    }

    /**
     * Ouvre une page de détail et lui transmet des données.
     *
     * @param cleMenu        entrée du menu à mettre en évidence
     * @param chemin         fichier FXML de la page
     * @param initialisation action qui reçoit le contrôleur de la page
     */
    public static <C> void ouvrir(String cleMenu, String chemin, Consumer<C> initialisation) {
        selectionMenu.accept(cleMenu);
        try {
            FXMLLoader chargeur = new FXMLLoader(Navigateur.class.getResource(chemin));
            Node page = chargeur.load();
            C controleur = chargeur.getController();
            initialisation.accept(controleur);
            afficher(page);
        } catch (IOException e) {
            JOURNAL.log(Level.SEVERE, "Ouverture impossible de " + chemin, e);
            afficher(messageErreur(e));
        }
    }

    private static void afficher(Node page) {
        zone.getChildren().setAll(page);
    }

    private static Node charger(String chemin) {
        try {
            return FXMLLoader.load(Navigateur.class.getResource(chemin));
        } catch (IOException e) {
            JOURNAL.log(Level.SEVERE, "Chargement impossible de " + chemin, e);
            return messageErreur(e);
        }
    }

    private static Label messageErreur(Exception e) {
        Label label = new Label("Erreur d'affichage : " + e.getMessage());
        label.getStyleClass().add("message-erreur");
        return label;
    }

    private static String chemin(String cleMenu) {
        return switch (cleMenu) {
            case "tableau-bord" -> "/fxml/TableauBord.fxml";
            case "tournois" -> "/fxml/Tournois.fxml";
            case "participants" -> "/fxml/Participants.fxml";
            case "equipes" -> "/fxml/Equipes.fxml";
            case "matchs" -> "/fxml/Matchs.fxml";
            case "classements" -> "/fxml/Classements.fxml";
            case "statistiques" -> "/fxml/Statistiques.fxml";
            case "historique" -> "/fxml/Historique.fxml";
            case "import-export" -> "/fxml/ImportExport.fxml";
            case "parametres" -> "/fxml/Parametres.fxml";
            default -> throw new IllegalArgumentException("Page inconnue : " + cleMenu);
        };
    }
}
