package com.tournapro.controleurs;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.StatutMatch;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Tournoi;
import com.tournapro.services.MatchService;
import com.tournapro.services.TournoiService;
import com.tournapro.taches.Taches;
import com.tournapro.utilitaires.Formats;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.HBox;
import javafx.util.StringConverter;

import java.util.List;

/**
 * Page « Matchs » : vue de tous les matchs, saisie du score puis validation officielle.
 * Une validation recalcule le classement et fait avancer le vainqueur dans le tableau.
 */
public class MatchsControleur {

    /** Données chargées ensemble : matchs et tournois (pour les filtres). */
    private record Chargement(List<Match> matchs, List<Tournoi> tournois) {
    }

    private final MatchService matchs = new MatchService();
    private final TournoiService tournois = new TournoiService();
    private final ObservableList<Match> donnees = FXCollections.observableArrayList();
    private final FilteredList<Match> filtres = new FilteredList<>(donnees, m -> true);

    @FXML private ProgressIndicator chargement;
    @FXML private Label messageErreur;
    @FXML private HBox bandeauSucces;
    @FXML private Label texteSucces;
    @FXML private ComboBox<Tournoi> choixTournoi;
    @FXML private ComboBox<StatutMatch> choixStatut;
    @FXML private Label compteur;

    @FXML private TableView<Match> table;
    @FXML private TableColumn<Match, String> colCode;
    @FXML private TableColumn<Match, String> colTournoi;
    @FXML private TableColumn<Match, String> colRencontre;
    @FXML private TableColumn<Match, String> colHoraire;
    @FXML private TableColumn<Match, String> colScore;
    @FXML private TableColumn<Match, StatutMatch> colStatut;
    @FXML private TableColumn<Match, Void> colValidation;

    @FXML
    public void initialize() {
        choixTournoi.getItems().add(null);
        choixTournoi.setConverter(new StringConverter<>() {
            @Override
            public String toString(Tournoi tournoi) {
                return tournoi == null ? "Tous les tournois" : tournoi.getNom();
            }

            @Override
            public Tournoi fromString(String texte) {
                return null;
            }
        });
        choixStatut.getItems().add(null);
        choixStatut.getItems().addAll(StatutMatch.values());
        choixStatut.setConverter(new StringConverter<>() {
            @Override
            public String toString(StatutMatch statut) {
                return statut == null ? "Tous les statuts" : statut.getLibelle();
            }

            @Override
            public StatutMatch fromString(String texte) {
                return null;
            }
        });

        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        colTournoi.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getTournoi().getNom() + " • Tour " + c.getValue().getTour()));
        colRencontre.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNomParticipant1() + " vs " + c.getValue().getNomParticipant2()));
        colHoraire.setCellValueFactory(c -> new SimpleStringProperty(Formats.horaire(c.getValue().getDateHeure())
                + (c.getValue().getTerrain() == null ? "" : " • " + c.getValue().getTerrain())));
        colScore.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getScoreAffichage()));
        colStatut.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getStatut()));
        colStatut.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(StatutMatch statut, boolean vide) {
                super.updateItem(statut, vide);
                if (vide || statut == null) {
                    setGraphic(null);
                    return;
                }
                Label badge = new Label(statut.getLibelle());
                badge.getStyleClass().addAll("badge", statut == StatutMatch.VALIDE ? "badge-vert"
                        : statut == StatutMatch.A_VALIDER ? "badge-orange" : "badge-bleu");
                setGraphic(badge);
            }
        });
        colValidation.setCellFactory(col -> new CelluleValidation());

        SortedList<Match> triees = new SortedList<>(filtres);
        triees.comparatorProperty().bind(table.comparatorProperty());
        table.setItems(triees);

        choixTournoi.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        choixStatut.valueProperty().addListener((obs, ancien, nouveau) -> appliquerFiltres());
        charger();
    }

    private void charger() {
        chargement.setVisible(true);
        Taches.lancer(() -> new Chargement(matchs.lister(), tournois.lister()),
                donneesChargees -> {
                    chargement.setVisible(false);
                    Tournoi selection = choixTournoi.getValue();
                    choixTournoi.getItems().clear();
                    choixTournoi.getItems().add(null);
                    choixTournoi.getItems().addAll(donneesChargees.tournois());
                    choixTournoi.setValue(selection);
                    donnees.setAll(donneesChargees.matchs());
                    appliquerFiltres();
                },
                erreur -> {
                    chargement.setVisible(false);
                    afficherErreur("Impossible de charger les matchs : " + erreur.getMessage());
                });
    }

    private void appliquerFiltres() {
        Tournoi tournoi = choixTournoi.getValue();
        StatutMatch statut = choixStatut.getValue();
        filtres.setPredicate(m ->
                (tournoi == null || m.getTournoi().getId().equals(tournoi.getId()))
                        && (statut == null || m.getStatut() == statut));
        compteur.setText(filtres.size() + " match(s) affiché(s)");
    }

    @FXML
    private void planifier() {
        Tournoi tournoi = choixTournoi.getValue();
        if (tournoi == null) {
            Dialogues.information("Choisissez d'abord un tournoi dans le filtre pour y planifier un match.");
            return;
        }
        List<com.tournapro.modeles.Participant> inscrits = tournoi.getParticipants();
        if (inscrits.size() < 2) {
            Dialogues.information("Ce tournoi doit compter au moins 2 participants inscrits.");
            return;
        }
        Dialogues.planifierMatch(inscrits).ifPresent(planification -> executer(
                "Planification impossible.",
                () -> matchs.planifier(tournoi.getId(), planification.participant1().getId(),
                        planification.participant2().getId(), planification.dateHeure(), planification.terrain()),
                "Match planifié."));
    }

    @FXML
    private void voirArbre() {
        Match selection = table.getSelectionModel().getSelectedItem();
        Tournoi tournoi = selection != null ? selection.getTournoi() : choixTournoi.getValue();
        if (tournoi != null && tournoi.getFormat() == FormatTournoi.ELIMINATION_DIRECTE) {
            Long id = tournoi.getId();
            Navigateur.ouvrir("matchs", "/fxml/Arbre.fxml", (ArbreControleur c) -> c.afficher(id));
        } else {
            Navigateur.aller("classements");
        }
    }

    @FXML
    private void fermerBandeau() {
        bandeauSucces.setVisible(false);
        bandeauSucces.setManaged(false);
    }

    private void saisir(Match match) {
        Dialogues.saisirScore(match).ifPresent(score -> executer("Saisie du score impossible.",
                () -> matchs.saisirScore(match.getId(), score.score1(), score.score2()),
                "Score enregistré pour le match " + match.getCode() + " : il reste à le valider."));
    }

    private void valider(Match match) {
        if (!Dialogues.confirmer("Valider le score " + match.getScoreAffichage() + " du match " + match.getCode()
                + " ? Le classement et l'arbre seront recalculés.")) {
            return;
        }
        executer("Validation impossible.", () -> matchs.validerScore(match.getId()),
                "Le score du match " + match.getCode() + " a été validé. Le classement et l'arbre ont été recalculés.");
    }

    /** Exécute une écriture en arrière-plan, puis recharge la liste et affiche un bandeau de confirmation. */
    private void executer(String contexte, Action action, String confirmation) {
        chargement.setVisible(true);
        Taches.lancer(() -> {
            action.executer();
            return null;
        }, ignore -> {
            chargement.setVisible(false);
            afficherSucces(confirmation);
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

    private void afficherSucces(String message) {
        texteSucces.setText(message);
        bandeauSucces.setManaged(true);
        bandeauSucces.setVisible(true);
    }

    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setManaged(true);
        messageErreur.setVisible(true);
    }

    /** Cellule « VALIDATION » : bouton selon l'étape du match, ou vainqueur une fois validé. */
    private class CelluleValidation extends TableCell<Match, Void> {

        private final Button bouton = new Button();

        CelluleValidation() {
            bouton.setOnAction(e -> {
                Match match = getTableRow() == null ? null : getTableRow().getItem();
                if (match == null) {
                    return;
                }
                if (match.getStatut() == StatutMatch.PROGRAMME) {
                    saisir(match);
                } else if (match.getStatut() == StatutMatch.A_VALIDER) {
                    valider(match);
                }
            });
        }

        @Override
        protected void updateItem(Void valeur, boolean vide) {
            super.updateItem(valeur, vide);
            Match match = vide || getTableRow() == null ? null : getTableRow().getItem();
            if (match == null) {
                setGraphic(null);
                return;
            }
            if (match.getStatut() == StatutMatch.VALIDE) {
                Label resultat = new Label(match.estNul() ? "Match nul"
                        : "Vainqueur : " + match.getVainqueur().getNomAffichage());
                resultat.getStyleClass().add("activite-detail");
                setGraphic(resultat);
                return;
            }
            bouton.setText(match.getStatut() == StatutMatch.PROGRAMME ? "Saisir score" : "Valider résultat");
            bouton.getStyleClass().setAll(match.getStatut() == StatutMatch.PROGRAMME ? "bouton-secondaire" : "bouton-principal");
            setGraphic(bouton);
        }
    }
}
