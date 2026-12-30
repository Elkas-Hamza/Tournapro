package com.tournapro.controleurs;

import com.tournapro.enumerations.Sport;
import com.tournapro.modeles.Joueur;
import com.tournapro.services.ImportExportService;
import com.tournapro.services.ParticipantService;
import com.tournapro.services.StatistiquesParticipant;
import com.tournapro.taches.Taches;
import com.tournapro.utilitaires.Formats;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.Locale;

/** Page « Participants » : répertoire des joueurs, fiche, ajout, modification, suppression et import CSV. */
public class ParticipantsControleur {

    private final ParticipantService participants = new ParticipantService();
    private final ImportExportService importExport = new ImportExportService();
    private final ObservableList<Joueur> donnees = FXCollections.observableArrayList();
    private final FilteredList<Joueur> filtres = new FilteredList<>(donnees, j -> true);

    @FXML private ProgressIndicator chargement;
    @FXML private Label messageErreur;
    @FXML private TextField champRecherche;
    @FXML private ComboBox<Sport> choixSport;
    @FXML private Label compteur;

    @FXML private TableView<Joueur> table;
    @FXML private TableColumn<Joueur, String> colLicence;
    @FXML private TableColumn<Joueur, String> colNom;
    @FXML private TableColumn<Joueur, String> colClub;
    @FXML private TableColumn<Joueur, String> colSport;
    @FXML private TableColumn<Joueur, String> colDate;

    @FXML private Label panneauVide;
    @FXML private VBox panneauDetail;
    @FXML private Label detailNom;
    @FXML private Label detailLicence;
    @FXML private Label detailSport;
    @FXML private Label detailClub;
    @FXML private Label detailCourriel;
    @FXML private Label detailTelephone;
    @FXML private Label detailNaissance;
    @FXML private Label statJoues;
    @FXML private Label statVictoires;
    @FXML private Label statDefaites;
    @FXML private Label statTaux;

    private int nombreTotal;

    @FXML
    public void initialize() {
        choixSport.getItems().add(null);
        choixSport.getItems().addAll(Sport.values());
        choixSport.setConverter(new StringConverter<>() {
            @Override
            public String toString(Sport sport) {
                return sport == null ? "Toutes disciplines" : sport.getLibelle();
            }

            @Override
            public Sport fromString(String texte) {
                return null;
            }
        });

        colLicence.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLicence()));
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomAffichage()));
        colClub.setCellValueFactory(c -> new SimpleStringProperty(valeur(c.getValue().getClub())));
        colSport.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSport().getLibelle()));
        colDate.setCellValueFactory(c -> new SimpleStringProperty(Formats.date(c.getValue().getDateInscription())));

        SortedList<Joueur> triees = new SortedList<>(filtres);
        triees.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(triees);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        choixSport.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> afficherFiche(nouveau));
        table.setRowFactory(tv -> {
            javafx.scene.control.TableRow<Joueur> ligne = new javafx.scene.control.TableRow<>();
            ligne.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !ligne.isEmpty()) {
                    modifier(ligne.getItem());
                }
            });
            return ligne;
        });

        charger();
    }

    private void charger() {
        chargement.setVisible(true);
        Taches.lancer(participants::listerJoueurs,
                liste -> {
                    chargement.setVisible(false);
                    nombreTotal = liste.size();
                    donnees.setAll(liste);
                    appliquerFiltres();
                },
                erreur -> {
                    chargement.setVisible(false);
                    afficherErreur("Impossible de charger les joueurs : " + erreur.getMessage());
                });
    }

    private void appliquerFiltres() {
        String texte = champRecherche.getText() == null ? "" : champRecherche.getText().trim().toLowerCase(Locale.FRENCH);
        Sport sport = choixSport.getValue();
        filtres.setPredicate(j ->
                (texte.isEmpty()
                        || j.getNomAffichage().toLowerCase(Locale.FRENCH).contains(texte)
                        || j.getLicence().toLowerCase(Locale.FRENCH).contains(texte)
                        || valeur(j.getClub()).toLowerCase(Locale.FRENCH).contains(texte))
                        && (sport == null || j.getSport() == sport));
        compteur.setText(filtres.size() + " résultat(s) sur " + nombreTotal);
    }

    private void afficherFiche(Joueur joueur) {
        boolean selection = joueur != null;
        panneauVide.setVisible(!selection);
        panneauVide.setManaged(!selection);
        panneauDetail.setVisible(selection);
        panneauDetail.setManaged(selection);
        if (!selection) {
            return;
        }
        detailNom.setText(joueur.getNomAffichage());
        detailLicence.setText(joueur.getLicence());
        detailSport.setText(joueur.getSport().getLibelle());
        detailClub.setText(valeur(joueur.getClub()));
        detailCourriel.setText(valeur(joueur.getCourriel()));
        detailTelephone.setText(valeur(joueur.getTelephone()));
        detailNaissance.setText(Formats.date(joueur.getDateNaissance()));
        statJoues.setText("-");
        statVictoires.setText("-");
        statDefaites.setText("-");
        statTaux.setText("");

        Taches.lancer(() -> participants.statistiques(joueur), stats -> afficherStatistiques(joueur, stats),
                erreur -> afficherErreur("Statistiques indisponibles : " + erreur.getMessage()));
    }

    private void afficherStatistiques(Joueur joueur, StatistiquesParticipant stats) {
        if (table.getSelectionModel().getSelectedItem() != joueur) {
            return;
        }
        statJoues.setText(String.valueOf(stats.joues()));
        statVictoires.setText(String.valueOf(stats.victoires()));
        statDefaites.setText(String.valueOf(stats.defaites()));
        statTaux.setText(stats.joues() == 0 ? "Aucun match validé" : String.format(Locale.FRENCH,
                "Taux de victoire : %.1f %%", stats.tauxVictoire()));
    }

    @FXML
    private void ajouter() {
        Dialogues.formulaireJoueur(null).ifPresent(donnees -> executer("Ajout impossible.",
                () -> participants.creerJoueur(donnees)));
    }

    @FXML
    private void modifierSelection() {
        Joueur selection = table.getSelectionModel().getSelectedItem();
        if (selection != null) {
            modifier(selection);
        }
    }

    @FXML
    private void supprimerSelection() {
        Joueur selection = table.getSelectionModel().getSelectedItem();
        if (selection != null) {
            supprimer(selection);
        }
    }

    @FXML
    private void importerCsv() {
        Dialogues.choisirFichierCsv(table).ifPresent(fichier -> {
            chargement.setVisible(true);
            Taches.lancer(() -> importExport.importerJoueurs(fichier), rapport -> {
                chargement.setVisible(false);
                Dialogues.afficherRapport("Import des joueurs terminé", rapport);
                charger();
            }, erreur -> {
                chargement.setVisible(false);
                Dialogues.signalerErreur("Import impossible. Vérifiez l'en-tête : nom;prenom;licence;sport", erreur);
            });
        });
    }

    private void modifier(Joueur joueur) {
        Dialogues.formulaireJoueur(joueur).ifPresent(donnees -> executer("Modification impossible.",
                () -> participants.modifierJoueur(joueur.getId(), donnees)));
    }

    private void supprimer(Joueur joueur) {
        if (!Dialogues.confirmer("Supprimer le joueur « " + joueur.getNomAffichage() + " » ? "
                + "Ses inscriptions et ses effectifs seront retirés.")) {
            return;
        }
        executer("Suppression impossible.", () -> participants.supprimer(joueur.getId()));
    }

    /** Exécute une écriture en arrière-plan puis recharge la liste. */
    private void executer(String contexte, Action action) {
        chargement.setVisible(true);
        Taches.lancer(() -> {
            action.executer();
            return null;
        }, ignore -> {
            chargement.setVisible(false);
            charger();
        }, erreur -> {
            chargement.setVisible(false);
            Dialogues.signalerErreur(contexte, erreur);
        });
    }

    @FunctionalInterface
    private interface Action {
        void executer() throws Exception;
    }

    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setManaged(true);
        messageErreur.setVisible(true);
    }

    private static String valeur(String texte) {
        return texte == null || texte.isBlank() ? "-" : texte;
    }
}
