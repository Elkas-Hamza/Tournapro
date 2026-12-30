package com.tournapro.controleurs;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.StatutMatch;
import com.tournapro.enumerations.StatutTournoi;
import com.tournapro.modeles.Tournoi;
import com.tournapro.services.TournoiService;
import com.tournapro.taches.Taches;
import com.tournapro.utilitaires.Formats;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.StringConverter;

import java.util.Locale;

/**
 * Page « Tournois » : liste filtrable, fiche rapide et actions (créer, modifier, supprimer, ouvrir).
 * Les données viennent de {@link TournoiService} et sont chargées hors du thread JavaFX.
 */
public class TournoisControleur {

    private final TournoiService service = new TournoiService();
    private final ObservableList<Tournoi> donnees = FXCollections.observableArrayList();
    private final FilteredList<Tournoi> filtres = new FilteredList<>(donnees, t -> true);

    @FXML private ProgressIndicator chargement;
    @FXML private Label messageErreur;
    @FXML private TextField champRecherche;
    @FXML private ComboBox<Sport> choixSport;
    @FXML private ComboBox<StatutTournoi> choixStatut;
    @FXML private Label compteur;

    @FXML private TableView<Tournoi> table;
    @FXML private TableColumn<Tournoi, String> colCode;
    @FXML private TableColumn<Tournoi, String> colNom;
    @FXML private TableColumn<Tournoi, String> colSport;
    @FXML private TableColumn<Tournoi, String> colFormat;
    @FXML private TableColumn<Tournoi, String> colInscrits;
    @FXML private TableColumn<Tournoi, StatutTournoi> colStatut;
    @FXML private TableColumn<Tournoi, Void> colActions;

    @FXML private Label panneauVide;
    @FXML private VBox panneauDetail;
    @FXML private Label detailCode;
    @FXML private Label detailStatut;
    @FXML private Label detailNom;
    @FXML private Label detailDiscipline;
    @FXML private Label detailFormat;
    @FXML private Label detailPeriode;
    @FXML private Label detailLieu;
    @FXML private Label detailParticipants;
    @FXML private Label detailProgression;
    @FXML private ProgressBar barreProgression;
    @FXML private Button boutonArbre;

    private int nombreTotal;

    @FXML
    public void initialize() {
        choixSport.getItems().add(null);
        choixSport.getItems().addAll(Sport.values());
        choixSport.setConverter(convertisseur(Sport::getLibelle, "Tous les sports"));
        choixSport.setValue(null);

        choixStatut.getItems().add(null);
        choixStatut.getItems().addAll(StatutTournoi.values());
        choixStatut.setConverter(convertisseur(StatutTournoi::getLibelle, "Tous les statuts"));
        choixStatut.setValue(null);

        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        colNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getNom()));
        colSport.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getSport().getLibelle()));
        colFormat.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFormat().getLibelle()));
        colInscrits.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNombreParticipants() + " / " + c.getValue().getCapaciteMax()));
        colStatut.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getStatut()));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(StatutTournoi statut, boolean vide) {
                super.updateItem(statut, vide);
                setGraphic(null);
                if (vide || statut == null) {
                    setText(null);
                    return;
                }
                Label badge = new Label(statut.getLibelle());
                badge.getStyleClass().addAll("badge", classeBadge(statut));
                setText(null);
                setGraphic(badge);
            }
        });
        colActions.setCellFactory(col -> new CelluleActions());

        SortedList<Tournoi> triees = new SortedList<>(filtres);
        triees.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(triees);

        champRecherche.textProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        choixSport.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        choixStatut.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        table.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> afficherDetail(nouveau));
        table.setRowFactory(tv -> {
            javafx.scene.control.TableRow<Tournoi> ligne = new javafx.scene.control.TableRow<>();
            ligne.setOnMouseClicked(e -> {
                if (e.getClickCount() == 2 && !ligne.isEmpty()) {
                    ouvrirFiche(ligne.getItem());
                }
            });
            return ligne;
        });

        charger();
    }

    private void charger() {
        chargement.setVisible(true);
        Taches.lancer(service::lister,
                liste -> {
                    chargement.setVisible(false);
                    nombreTotal = liste.size();
                    donnees.setAll(liste);
                    appliquerFiltres();
                },
                erreur -> {
                    chargement.setVisible(false);
                    afficherErreur("Impossible de charger les tournois : " + erreur.getMessage());
                });
    }

    private void appliquerFiltres() {
        String texte = champRecherche.getText() == null ? "" : champRecherche.getText().trim().toLowerCase(Locale.FRENCH);
        Sport sport = choixSport.getValue();
        StatutTournoi statut = choixStatut.getValue();
        filtres.setPredicate(t ->
                (texte.isEmpty() || t.getNom().toLowerCase(Locale.FRENCH).contains(texte)
                        || t.getCode().toLowerCase(Locale.FRENCH).contains(texte))
                        && (sport == null || t.getSport() == sport)
                        && (statut == null || t.getStatut() == statut));
        compteur.setText(filtres.size() + " sur " + nombreTotal + " tournois");
    }

    private void afficherDetail(Tournoi tournoi) {
        boolean selection = tournoi != null;
        panneauVide.setVisible(!selection);
        panneauVide.setManaged(!selection);
        panneauDetail.setVisible(selection);
        panneauDetail.setManaged(selection);
        if (!selection) {
            return;
        }

        long validés = tournoi.getMatchs().stream().filter(m -> m.getStatut() == StatutMatch.VALIDE).count();
        int totalMatchs = tournoi.getMatchs().size();
        detailCode.setText(tournoi.getCode());
        detailStatut.setText(tournoi.getStatut().getLibelle());
        detailStatut.getStyleClass().setAll("badge", classeBadge(tournoi.getStatut()));
        detailNom.setText(tournoi.getNom());
        detailDiscipline.setText(tournoi.getSport().getLibelle());
        detailFormat.setText(tournoi.getFormat().getLibelle());
        detailPeriode.setText(Formats.date(tournoi.getDateDebut()) + " - " + Formats.date(tournoi.getDateFin()));
        detailLieu.setText(tournoi.getLieu() == null ? "-" : tournoi.getLieu());
        detailParticipants.setText(tournoi.getNombreParticipants() + " / " + tournoi.getCapaciteMax());
        detailProgression.setText(validés + " / " + totalMatchs);
        barreProgression.setProgress(totalMatchs == 0 ? 0 : (double) validés / totalMatchs);

        boolean arbre = tournoi.getFormat() == FormatTournoi.ELIMINATION_DIRECTE;
        boutonArbre.setText(arbre ? "Ouvrir l'arbre de tournoi" : "Voir le classement");
        boutonArbre.setOnAction(e -> {
            if (arbre) {
                ouvrirArbre(tournoi);
            } else {
                Navigateur.aller("classements");
            }
        });
    }

    @FXML
    private void ouvrirArbres() {
        Navigateur.ouvrir("tournois", "/fxml/Arbre.fxml", (ArbreControleur c) -> c.afficher(null));
    }

    @FXML
    private void creerTournoi() {
        Navigateur.ouvrir("tournois", "/fxml/TournoiFormulaire.fxml", (TournoiFormulaireControleur c) -> c.preparerCreation());
    }

    @FXML
    private void ouvrirArbreSelection() {
        Tournoi selection = table.getSelectionModel().getSelectedItem();
        if (selection != null) {
            ouvrirArbre(selection);
        }
    }

    @FXML
    private void ouvrirFicheSelection() {
        Tournoi selection = table.getSelectionModel().getSelectedItem();
        if (selection != null) {
            ouvrirFiche(selection);
        }
    }

    @FXML
    private void modifierSelection() {
        Tournoi selection = table.getSelectionModel().getSelectedItem();
        if (selection != null) {
            modifier(selection);
        }
    }

    @FXML
    private void supprimerSelection() {
        Tournoi selection = table.getSelectionModel().getSelectedItem();
        if (selection != null) {
            supprimer(selection);
        }
    }

    private void ouvrirArbre(Tournoi tournoi) {
        Navigateur.ouvrir("tournois", "/fxml/Arbre.fxml", (ArbreControleur c) -> c.afficher(tournoi.getId()));
    }

    private void ouvrirFiche(Tournoi tournoi) {
        Navigateur.ouvrir("tournois", "/fxml/TournoiDetail.fxml", (TournoiDetailControleur c) -> c.charger(tournoi.getId()));
    }

    private void modifier(Tournoi tournoi) {
        Navigateur.ouvrir("tournois", "/fxml/TournoiFormulaire.fxml",
                (TournoiFormulaireControleur c) -> c.preparerModification(tournoi));
    }

    private void supprimer(Tournoi tournoi) {
        if (!Dialogues.confirmer("Supprimer le tournoi « " + tournoi.getNom() + " » ? Cette action est définitive.")) {
            return;
        }
        chargement.setVisible(true);
        Taches.lancer(() -> {
            service.supprimer(tournoi.getId());
            return null;
        }, ignore -> {
            chargement.setVisible(false);
            charger();
        }, erreur -> {
            chargement.setVisible(false);
            Dialogues.signalerErreur("Suppression impossible.", erreur);
        });
    }

    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setManaged(true);
        messageErreur.setVisible(true);
    }

    private static String classeBadge(StatutTournoi statut) {
        return switch (statut) {
            case EN_COURS -> "badge-vert";
            case INSCRIPTIONS, PLANIFIE -> "badge-bleu";
            case TERMINE -> "badge-gris";
        };
    }

    private static <T> StringConverter<T> convertisseur(java.util.function.Function<T, String> libelle, String tous) {
        return new StringConverter<>() {
            @Override
            public String toString(T valeur) {
                return valeur == null ? tous : libelle.apply(valeur);
            }

            @Override
            public T fromString(String texte) {
                return null;
            }
        };
    }

    /** Cellule « ACTIONS » : boutons Modifier et Supprimer pour la ligne courante. */
    private class CelluleActions extends TableCell<Tournoi, Void> {

        private final Button boutonModifier = new Button("Modifier");
        private final Button boutonSupprimer = new Button("Supprimer");
        private final HBox conteneur = new HBox(6, boutonModifier, boutonSupprimer);

        CelluleActions() {
            boutonModifier.getStyleClass().add("bouton-secondaire");
            boutonSupprimer.getStyleClass().add("bouton-danger");
            boutonModifier.setTooltip(new Tooltip("Modifier ce tournoi"));
            boutonSupprimer.setTooltip(new Tooltip("Supprimer ce tournoi (seulement s'il n'a pas commencé)"));
            boutonModifier.setOnAction(e -> {
                Tournoi tournoi = getTableRow() == null ? null : getTableRow().getItem();
                if (tournoi != null) {
                    modifier(tournoi);
                }
            });
            boutonSupprimer.setOnAction(e -> {
                Tournoi tournoi = getTableRow() == null ? null : getTableRow().getItem();
                if (tournoi != null) {
                    supprimer(tournoi);
                }
            });
        }

        @Override
        protected void updateItem(Void valeur, boolean vide) {
            super.updateItem(valeur, vide);
            setGraphic(vide ? null : conteneur);
        }
    }
}
