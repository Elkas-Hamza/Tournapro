package com.tournapro.controleurs;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.modeles.Tournoi;
import com.tournapro.services.TournoiService;
import com.tournapro.taches.Taches;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.util.StringConverter;

import java.util.List;

/** Page des tableaux à élimination directe. Un tournoi peut être choisi dans la liste. */
public class ArbreControleur {

    private final TournoiService service = new TournoiService();
    private Long idDemande;

    @FXML private ComboBox<Tournoi> choixTournoi;
    @FXML private ScrollPane zone;
    @FXML private Label message;
    @FXML private Label titre;
    @FXML private ProgressIndicator chargement;

    @FXML
    public void initialize() {
        choixTournoi.setConverter(new StringConverter<>() {
            @Override
            public String toString(Tournoi tournoi) {
                return tournoi == null ? "" : tournoi.getNom() + " (" + tournoi.getCode() + ")";
            }

            @Override
            public Tournoi fromString(String texte) {
                return null;
            }
        });
        choixTournoi.valueProperty().addListener((obs, ancien, nouveau) -> {
            if (nouveau != null) {
                afficherTableau(nouveau);
            }
        });
        charger();
    }

    /** Affiche le tableau du tournoi indiqué, ou le premier disponible si {@code id} est vide. */
    public void afficher(Long id) {
        idDemande = id;
    }

    private void charger() {
        chargement.setVisible(true);
        Taches.lancer(() -> service.lister().stream()
                        .filter(t -> t.getFormat() == FormatTournoi.ELIMINATION_DIRECTE)
                        .toList(),
                (List<Tournoi> liste) -> {
                    chargement.setVisible(false);
                    choixTournoi.getItems().setAll(liste);
                    if (liste.isEmpty()) {
                        message.setText("Aucun tournoi à élimination directe pour le moment.");
                        return;
                    }
                    Tournoi cible = liste.stream()
                            .filter(t -> idDemande != null && idDemande.equals(t.getId()))
                            .findFirst()
                            .orElse(liste.get(0));
                    choixTournoi.setValue(cible);
                },
                erreur -> {
                    chargement.setVisible(false);
                    message.setText("Impossible de charger les tournois : " + erreur.getMessage());
                });
    }

    private void afficherTableau(Tournoi tournoi) {
        titre.setText("Tableau à élimination directe — " + tournoi.getNom());
        zone.setContent(ArbreTableau.construire(tournoi));
        message.setText(tournoi.getMatchs().isEmpty()
                ? "Le tableau n'est pas encore généré : ouvrez la fiche du tournoi pour générer les matchs."
                : "Les vainqueurs avancent automatiquement après chaque validation de score.");
    }

    @FXML
    private void ouvrirFiche() {
        Tournoi selection = choixTournoi.getValue();
        if (selection != null) {
            Navigateur.ouvrir("tournois", "/fxml/TournoiDetail.fxml",
                    (TournoiDetailControleur c) -> c.charger(selection.getId()));
        }
    }
}
