package com.tournapro.controleurs;

import com.tournapro.services.HistoriqueService;
import com.tournapro.services.LigneHistorique;
import com.tournapro.taches.Taches;
import com.tournapro.utilitaires.Formats;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;

import java.util.Locale;

/** Page « Historique » : palmarès des tournois terminés, avec recherche et classement final. */
public class HistoriqueControleur {

    private final HistoriqueService service = new HistoriqueService();
    private final ObservableList<LigneHistorique> donnees = FXCollections.observableArrayList();
    private final FilteredList<LigneHistorique> filtres = new FilteredList<>(donnees, l -> true);

    @FXML private ProgressIndicator chargement;
    @FXML private Label messageErreur;
    @FXML private TextField champRecherche;
    @FXML private Label compteur;
    @FXML private TableView<LigneHistorique> table;
    @FXML private TableColumn<LigneHistorique, String> colCode;
    @FXML private TableColumn<LigneHistorique, String> colNom;
    @FXML private TableColumn<LigneHistorique, String> colSport;
    @FXML private TableColumn<LigneHistorique, String> colCloture;
    @FXML private TableColumn<LigneHistorique, String> colVainqueur;
    @FXML private TableColumn<LigneHistorique, String> colFinaliste;
    @FXML private Label classementDetail;

    @FXML
    public void initialize() {
        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().code()));
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().nom()));
        colSport.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().sport().getLibelle()));
        colCloture.setCellValueFactory(c -> new SimpleStringProperty(Formats.date(c.getValue().dateCloture())));
        colVainqueur.setCellValueFactory(c -> new SimpleStringProperty(valeur(c.getValue().vainqueur())));
        colFinaliste.setCellValueFactory(c -> new SimpleStringProperty(valeur(c.getValue().finaliste())));

        SortedList<LigneHistorique> triees = new SortedList<>(filtres);
        triees.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(triees);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> appliquerFiltre());
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, ligne) -> {
            classementDetail.setText(ligne == null ? "" : "Classement final : "
                    + String.join(" • ", ligne.classementFinal()));
        });

        charger();
    }

    private void charger() {
        chargement.setVisible(true);
        Taches.lancer(service::lister,
                liste -> {
                    chargement.setVisible(false);
                    donnees.setAll(liste);
                    appliquerFiltre();
                },
                erreur -> {
                    chargement.setVisible(false);
                    messageErreur.setText("Impossible de charger l'historique : " + erreur.getMessage());
                    messageErreur.setManaged(true);
                    messageErreur.setVisible(true);
                });
    }

    private void appliquerFiltre() {
        String texte = champRecherche.getText() == null ? "" : champRecherche.getText().trim().toLowerCase(Locale.FRENCH);
        filtres.setPredicate(l -> texte.isEmpty()
                || l.nom().toLowerCase(Locale.FRENCH).contains(texte)
                || valeur(l.vainqueur()).toLowerCase(Locale.FRENCH).contains(texte));
        compteur.setText(filtres.size() + " tournoi(s) terminé(s)");
    }

    private static String valeur(String texte) {
        return texte == null || texte.isBlank() ? "-" : texte;
    }
}
