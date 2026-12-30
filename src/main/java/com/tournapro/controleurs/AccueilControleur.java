package com.tournapro.controleurs;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * Contrôleur du cadre principal : menu latéral et zone de page.
 * Chaque bouton du menu porte sa clé de page dans {@code userData}.
 */
public class AccueilControleur {

    @FXML
    private VBox menu;

    @FXML
    private StackPane zoneCentrale;

    @FXML
    public void initialize() {
        Navigateur.attacher(zoneCentrale, this::mettreEnEvidence);
        Navigateur.aller("tableau-bord");
    }

    /** Action commune à tous les boutons du menu. */
    @FXML
    private void naviguer(ActionEvent evenement) {
        Button bouton = (Button) evenement.getSource();
        Navigateur.aller((String) bouton.getUserData());
    }

    private void mettreEnEvidence(String cle) {
        for (Node noeud : menu.getChildren()) {
            if (noeud instanceof Button bouton) {
                if (cle.equals(bouton.getUserData())) {
                    bouton.getStyleClass().add("bouton-menu-actif");
                } else {
                    bouton.getStyleClass().remove("bouton-menu-actif");
                }
            }
        }
    }
}
