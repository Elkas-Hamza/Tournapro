package com.tournapro.controleurs;

import com.tournapro.enumerations.Sport;
import com.tournapro.modeles.Equipe;
import com.tournapro.modeles.Joueur;
import com.tournapro.services.ImportExportService;
import com.tournapro.services.ParticipantService;
import com.tournapro.taches.Taches;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.List;
import java.util.Locale;

/** Page « Équipes » : répertoire, effectif, capitaine, import CSV. */
public class EquipesControleur {

    private final ParticipantService participants = new ParticipantService();
    private final ImportExportService importExport = new ImportExportService();
    private final ObservableList<Equipe> donnees = FXCollections.observableArrayList();
    private final FilteredList<Equipe> filtres = new FilteredList<>(donnees, e -> true);
    private final ObservableList<Joueur> membres = FXCollections.observableArrayList();

    @FXML private ProgressIndicator chargement;
    @FXML private Label messageErreur;
    @FXML private TextField champRecherche;
    @FXML private ComboBox<Sport> choixSport;
    @FXML private Label compteur;

    @FXML private TableView<Equipe> table;
    @FXML private TableColumn<Equipe, String> colCode;
    @FXML private TableColumn<Equipe, String> colNom;
    @FXML private TableColumn<Equipe, String> colSport;
    @FXML private TableColumn<Equipe, String> colCapitaine;
    @FXML private TableColumn<Equipe, String> colMembres;

    @FXML private Label panneauVide;
    @FXML private VBox panneauDetail;
    @FXML private Label detailCode;
    @FXML private Label detailNom;
    @FXML private Label detailSport;
    @FXML private Label detailClub;
    @FXML private Label effectifTitre;
    @FXML private ListView<Joueur> listeMembres;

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

        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNomAffichage()));
        colSport.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSport().getLibelle()));
        colCapitaine.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getCapitaine() == null ? "-" : c.getValue().getCapitaine().getNomAffichage()));
        colMembres.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getNombreMembres())));

        listeMembres.setItems(membres);
        listeMembres.setCellFactory(liste -> new ListCell<>() {
            @Override
            protected void updateItem(Joueur joueur, boolean vide) {
                super.updateItem(joueur, vide);
                if (vide || joueur == null) {
                    setText(null);
                    return;
                }
                Equipe equipe = table.getSelectionModel().getSelectedItem();
                boolean capitaine = equipe != null && joueur.equals(equipe.getCapitaine());
                setText(joueur.getNomAffichage() + (capitaine ? "  •  capitaine" : ""));
            }
        });

        SortedList<Equipe> triees = new SortedList<>(filtres);
        triees.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(triees);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        choixSport.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> afficherFiche(nouveau));

        charger();
    }

    private void charger() {
        chargement.setVisible(true);
        Taches.lancer(participants::listerEquipes,
                liste -> {
                    chargement.setVisible(false);
                    nombreTotal = liste.size();
                    donnees.setAll(liste);
                    appliquerFiltres();
                    if (table.getSelectionModel().getSelectedItem() != null) {
                        afficherFiche(table.getSelectionModel().getSelectedItem());
                    }
                },
                erreur -> {
                    chargement.setVisible(false);
                    afficherErreur("Impossible de charger les équipes : " + erreur.getMessage());
                });
    }

    private void appliquerFiltres() {
        String texte = champRecherche.getText() == null ? "" : champRecherche.getText().trim().toLowerCase(Locale.FRENCH);
        Sport sport = choixSport.getValue();
        filtres.setPredicate(e ->
                (texte.isEmpty() || e.getNom().toLowerCase(Locale.FRENCH).contains(texte)
                        || e.getCode().toLowerCase(Locale.FRENCH).contains(texte))
                        && (sport == null || e.getSport() == sport));
        compteur.setText(filtres.size() + " équipe(s) sur " + nombreTotal);
    }

    private void afficherFiche(Equipe equipe) {
        boolean selection = equipe != null;
        panneauVide.setVisible(!selection);
        panneauVide.setManaged(!selection);
        panneauDetail.setVisible(selection);
        panneauDetail.setManaged(selection);
        if (!selection) {
            membres.clear();
            return;
        }
        detailCode.setText(equipe.getCode());
        detailNom.setText(equipe.getNom());
        detailSport.setText(equipe.getSport().getLibelle());
        detailClub.setText(equipe.getClub() == null || equipe.getClub().isBlank() ? "-" : equipe.getClub());
        effectifTitre.setText("Effectif (" + equipe.getNombreMembres() + ")");
        membres.setAll(equipe.getMembres());
        listeMembres.refresh();
    }

    @FXML
    private void ajouter() {
        Dialogues.formulaireEquipe(null).ifPresent(donnees -> executer("Création impossible.",
                () -> participants.creerEquipe(donnees)));
    }

    @FXML
    private void modifierSelection() {
        Equipe selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            return;
        }
        Dialogues.formulaireEquipe(selection).ifPresent(donnees -> executer("Modification impossible.",
                () -> participants.modifierEquipe(selection.getId(), donnees)));
    }

    @FXML
    private void supprimerSelection() {
        Equipe selection = table.getSelectionModel().getSelectedItem();
        if (selection == null) {
            return;
        }
        if (Dialogues.confirmer("Supprimer l'équipe « " + selection.getNom() + " » ?")) {
            executer("Suppression impossible.", () -> participants.supprimer(selection.getId()));
        }
    }

    /** Propose les joueurs du même sport qui ne sont pas encore dans l'équipe. */
    @FXML
    private void ajouterMembre() {
        Equipe equipe = table.getSelectionModel().getSelectedItem();
        if (equipe == null) {
            return;
        }
        Taches.lancer(participants::listerJoueurs, joueurs -> {
            List<Joueur> disponibles = joueurs.stream()
                    .filter(j -> j.getSport() == equipe.getSport() && !equipe.getMembres().contains(j))
                    .toList();
            if (disponibles.isEmpty()) {
                Dialogues.information("Aucun joueur disponible pour ce sport (" + equipe.getSport().getLibelle() + ").");
                return;
            }
            Dialogues.choisirJoueur("Ajouter à l'effectif", disponibles).ifPresent(joueur ->
                    executer("Ajout impossible.", () -> participants.ajouterMembre(equipe.getId(), joueur.getId())));
        }, erreur -> Dialogues.signalerErreur("Chargement des joueurs impossible.", erreur));
    }

    @FXML
    private void retirerMembre() {
        Equipe equipe = table.getSelectionModel().getSelectedItem();
        Joueur joueur = listeMembres.getSelectionModel().getSelectedItem();
        if (equipe == null || joueur == null) {
            Dialogues.information("Sélectionnez d'abord un membre dans l'effectif.");
            return;
        }
        executer("Retrait impossible.", () -> participants.retirerMembre(equipe.getId(), joueur.getId()));
    }

    @FXML
    private void designerCapitaine() {
        Equipe equipe = table.getSelectionModel().getSelectedItem();
        Joueur joueur = listeMembres.getSelectionModel().getSelectedItem();
        if (equipe == null || joueur == null) {
            Dialogues.information("Sélectionnez le futur capitaine dans l'effectif.");
            return;
        }
        executer("Désignation impossible.", () -> participants.definirCapitaine(equipe.getId(), joueur.getId()));
    }

    @FXML
    private void importerCsv() {
        Dialogues.choisirFichierCsv(table).ifPresent(fichier -> {
            chargement.setVisible(true);
            Taches.lancer(() -> importExport.importerEquipes(fichier), rapport -> {
                chargement.setVisible(false);
                Dialogues.afficherRapport("Import des équipes terminé", rapport);
                charger();
            }, erreur -> {
                chargement.setVisible(false);
                Dialogues.signalerErreur("Import impossible. En-tête attendu : code;nom;capitaine;club", erreur);
            });
        });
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
}
