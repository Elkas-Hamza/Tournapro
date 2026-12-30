package com.tournapro.controleurs;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.modeles.Classement;
import com.tournapro.modeles.LigneClassement;
import com.tournapro.modeles.Tournoi;
import com.tournapro.services.ClassementService;
import com.tournapro.services.ImportExportService;
import com.tournapro.services.TournoiService;
import com.tournapro.taches.Taches;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.util.StringConverter;

import java.util.List;

/** Page « Classements » : classement d'un championnat et export CSV. */
public class ClassementsControleur {

    private final TournoiService tournois = new TournoiService();
    private final ClassementService classements = new ClassementService();
    private final ImportExportService importExport = new ImportExportService();

    @FXML private ProgressIndicator chargement;
    @FXML private Label messageErreur;
    @FXML private Button boutonExporter;
    @FXML private ComboBox<Tournoi> choixTournoi;
    @FXML private Label compteur;

    @FXML private TableView<LigneClassement> table;
    @FXML private TableColumn<LigneClassement, String> colPosition;
    @FXML private TableColumn<LigneClassement, String> colParticipant;
    @FXML private TableColumn<LigneClassement, String> colJoues;
    @FXML private TableColumn<LigneClassement, String> colVictoires;
    @FXML private TableColumn<LigneClassement, String> colNuls;
    @FXML private TableColumn<LigneClassement, String> colDefaites;
    @FXML private TableColumn<LigneClassement, String> colDifference;
    @FXML private TableColumn<LigneClassement, String> colPoints;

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
        choixTournoi.valueProperty().addListener((obs, ancien, nouveau) -> afficher(nouveau));

        colPosition.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getPosition()));
        colParticipant.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getParticipant().getNomAffichage()));
        colJoues.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getJoues())));
        colVictoires.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getVictoires())));
        colNuls.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getNuls())));
        colDefaites.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDefaites())));
        colDifference.setCellValueFactory(c -> new SimpleStringProperty(String.format("%+d", c.getValue().getDifference())));
        colPoints.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getPoints())));

        charger();
    }

    private void charger() {
        chargement.setVisible(true);
        Taches.lancer(() -> tournois.lister().stream()
                        .filter(t -> t.getFormat() == FormatTournoi.CHAMPIONNAT)
                        .toList(),
                (List<Tournoi> liste) -> {
                    chargement.setVisible(false);
                    choixTournoi.getItems().setAll(liste);
                    if (!liste.isEmpty()) {
                        choixTournoi.setValue(liste.get(0));
                    } else {
                        afficher(null);
                    }
                },
                erreur -> {
                    chargement.setVisible(false);
                    afficherErreur("Impossible de charger les tournois : " + erreur.getMessage());
                });
    }

    private void afficher(Tournoi tournoi) {
        boutonExporter.setDisable(tournoi == null);
        if (tournoi == null) {
            table.setItems(FXCollections.emptyObservableList());
            compteur.setText("");
            return;
        }
        Taches.lancer(() -> classements.classer(tournoi.getId()), (Classement classement) -> {
            table.setItems(FXCollections.observableArrayList(classement.getLignes()));
            compteur.setText(classement.getLignes().size() + " participant(s)");
        }, erreur -> afficherErreur("Classement indisponible : " + erreur.getMessage()));
    }

    @FXML
    private void exporter() {
        Tournoi tournoi = choixTournoi.getValue();
        if (tournoi == null) {
            return;
        }
        Dialogues.choisirDestination(table, "classement-" + tournoi.getCode() + ".csv", "csv").ifPresent(fichier -> {
            chargement.setVisible(true);
            Taches.lancer(() -> {
                importExport.exporterClassement(tournoi.getId(), fichier);
                return null;
            }, ignore -> {
                chargement.setVisible(false);
                Dialogues.information("Classement exporté dans " + fichier.getFileName() + " (séparateur « ; », UTF-8).");
            }, erreur -> {
                chargement.setVisible(false);
                Dialogues.signalerErreur("Export du classement impossible.", erreur);
            });
        });
    }

    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setManaged(true);
        messageErreur.setVisible(true);
    }
}
