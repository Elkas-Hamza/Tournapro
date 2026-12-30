package com.tournapro.controleurs;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.StatutMatch;
import com.tournapro.enumerations.StatutTournoi;
import com.tournapro.modeles.Classement;
import com.tournapro.modeles.Inscription;
import com.tournapro.modeles.LigneClassement;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Participant;
import com.tournapro.modeles.Tournoi;
import com.tournapro.services.ClassementService;
import com.tournapro.services.MatchService;
import com.tournapro.services.ParticipantService;
import com.tournapro.services.TournoiService;
import com.tournapro.taches.Taches;
import com.tournapro.utilitaires.Formats;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TabPane;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;

/**
 * Fiche d'un tournoi : onglets Informations, Participants, Matchs et Résultats.
 * Chaque action modifie les données via les services, puis recharge la fiche.
 */
public class TournoiDetailControleur {

    private final TournoiService tournois = new TournoiService();
    private final ParticipantService participants = new ParticipantService();
    private final MatchService matchs = new MatchService();

    private Long idTournoi;
    private Tournoi tournoiCourant;

    @FXML private ProgressIndicator chargement;
    @FXML private Label messageErreur;
    @FXML private Label titre;
    @FXML private Label sousTitre;
    @FXML private Label statut;
    @FXML private TabPane onglets;

    @FXML private Label infoSport;
    @FXML private Label infoFormat;
    @FXML private Label infoParticipation;
    @FXML private Label infoPeriode;
    @FXML private Label infoLieu;
    @FXML private Label infoDescription;
    @FXML private Label avancementParticipants;
    @FXML private Label avancementMatchs;
    @FXML private ProgressBar barreAvancement;

    @FXML private TableView<Inscription> tableInscrits;
    @FXML private TableColumn<Inscription, String> colInscritCode;
    @FXML private TableColumn<Inscription, String> colInscritNom;
    @FXML private TableColumn<Inscription, String> colInscritType;
    @FXML private TableColumn<Inscription, String> colInscritDate;

    @FXML private Button boutonGenerer;
    @FXML private Button boutonSaisir;
    @FXML private Button boutonValider;
    @FXML private TableView<Match> tableMatchs;
    @FXML private TableColumn<Match, String> colMatchCode;
    @FXML private TableColumn<Match, String> colMatchPhase;
    @FXML private TableColumn<Match, String> colMatchRencontre;
    @FXML private TableColumn<Match, String> colMatchHoraire;
    @FXML private TableColumn<Match, String> colMatchScore;
    @FXML private TableColumn<Match, String> colMatchStatut;
    @FXML private TableColumn<Match, String> colMatchVainqueur;

    @FXML private Label titreResultats;
    @FXML private ScrollPane zoneArbre;
    @FXML private TableView<LigneClassement> tableClassement;
    @FXML private TableColumn<LigneClassement, String> colPos;
    @FXML private TableColumn<LigneClassement, String> colPart;
    @FXML private TableColumn<LigneClassement, String> colJoues;
    @FXML private TableColumn<LigneClassement, String> colVict;
    @FXML private TableColumn<LigneClassement, String> colNuls;
    @FXML private TableColumn<LigneClassement, String> colDef;
    @FXML private TableColumn<LigneClassement, String> colDiff;
    @FXML private TableColumn<LigneClassement, String> colPts;

    @FXML
    public void initialize() {
        colInscritCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getParticipant().getCode()));
        colInscritNom.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getParticipant().getNomAffichage()));
        colInscritType.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getParticipant().getTypeParticipation().getLibelle()));
        colInscritDate.setCellValueFactory(c -> new SimpleStringProperty(Formats.date(c.getValue().getDateInscription())));

        colMatchCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCode()));
        colMatchPhase.setCellValueFactory(c -> new SimpleStringProperty("Tour " + c.getValue().getTour()));
        colMatchRencontre.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getNomParticipant1() + " vs " + c.getValue().getNomParticipant2()));
        colMatchHoraire.setCellValueFactory(c -> new SimpleStringProperty(Formats.horaire(c.getValue().getDateHeure())
                + (c.getValue().getTerrain() == null ? "" : " • " + c.getValue().getTerrain())));
        colMatchScore.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getScoreAffichage()));
        colMatchStatut.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatut().getLibelle()));
        colMatchVainqueur.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getVainqueur() == null ? "-" : c.getValue().getVainqueur().getNomAffichage()));

        colPos.setCellValueFactory(c -> new SimpleStringProperty("#" + c.getValue().getPosition()));
        colPart.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getParticipant().getNomAffichage()));
        colJoues.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getJoues())));
        colVict.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getVictoires())));
        colNuls.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getNuls())));
        colDef.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getDefaites())));
        colDiff.setCellValueFactory(c -> new SimpleStringProperty(String.format("%+d", c.getValue().getDifference())));
        colPts.setCellValueFactory(c -> new SimpleStringProperty(String.valueOf(c.getValue().getPoints())));

        tableMatchs.getSelectionModel().selectedItemProperty().addListener((obs, ancien, nouveau) -> mettreAJourBoutonsMatch(nouveau));
        mettreAJourBoutonsMatch(null);
    }

    /** Charge la fiche du tournoi identifié par {@code id}. */
    public void charger(Long id) {
        idTournoi = id;
        messageErreur.setManaged(false);
        messageErreur.setVisible(false);
        chargement.setVisible(true);
        Taches.lancer(() -> tournois.trouver(id).orElseThrow(() -> new IllegalStateException("Tournoi introuvable.")),
                tournoi -> {
                    chargement.setVisible(false);
                    afficher(tournoi);
                },
                erreur -> {
                    chargement.setVisible(false);
                    afficherErreur("Impossible de charger le tournoi : " + erreur.getMessage());
                });
    }

    private void afficher(Tournoi tournoi) {
        tournoiCourant = tournoi;
        titre.setText(tournoi.getNom());
        sousTitre.setText(tournoi.getCode() + " • " + tournoi.getSport().getLibelle() + " • " + tournoi.getFormat().getLibelle());
        statut.setText(tournoi.getStatut().getLibelle());
        statut.getStyleClass().setAll("badge", tournoi.getStatut() == StatutTournoi.EN_COURS ? "badge-vert"
                : tournoi.getStatut() == StatutTournoi.TERMINE ? "badge-gris" : "badge-bleu");

        infoSport.setText(tournoi.getSport().getLibelle());
        infoFormat.setText(tournoi.getFormat().getLibelle());
        infoParticipation.setText(tournoi.getTypeParticipation().getLibelle());
        infoPeriode.setText(Formats.date(tournoi.getDateDebut()) + " - " + Formats.date(tournoi.getDateFin()));
        infoLieu.setText(tournoi.getLieu() == null ? "-" : tournoi.getLieu());
        infoDescription.setText(tournoi.getDescription() == null ? "-" : tournoi.getDescription());

        long validés = tournoi.getMatchs().stream().filter(m -> m.getStatut() == StatutMatch.VALIDE).count();
        int totalMatchs = tournoi.getMatchs().size();
        avancementParticipants.setText(tournoi.getNombreParticipants() + " / " + tournoi.getCapaciteMax());
        avancementMatchs.setText(validés + " / " + totalMatchs);
        barreAvancement.setProgress(totalMatchs == 0 ? 0 : (double) validés / totalMatchs);

        tableInscrits.setItems(FXCollections.observableArrayList(tournoi.getInscriptions()));
        tableMatchs.setItems(FXCollections.observableArrayList(tournoi.getMatchs()));
        boutonGenerer.setDisable(totalMatchs > 0);

        afficherResultats(tournoi);
        mettreAJourBoutonsMatch(tableMatchs.getSelectionModel().getSelectedItem());
    }

    private void afficherResultats(Tournoi tournoi) {
        boolean eliminationDirecte = tournoi.getFormat() == FormatTournoi.ELIMINATION_DIRECTE;
        zoneArbre.setVisible(eliminationDirecte);
        zoneArbre.setManaged(eliminationDirecte);
        tableClassement.setVisible(!eliminationDirecte);
        tableClassement.setManaged(!eliminationDirecte);
        if (eliminationDirecte) {
            titreResultats.setText("Tableau à élimination directe");
            zoneArbre.setContent(ArbreTableau.construire(tournoi));
        } else {
            titreResultats.setText("Classement du championnat (victoire 3 pts, nul 1 pt, défaite 0 pt)");
            Classement classement = ClassementService.calculer(tournoi);
            tableClassement.setItems(FXCollections.observableArrayList(classement.getLignes()));
        }
    }

    private void mettreAJourBoutonsMatch(Match selection) {
        boolean matchChoisi = selection != null;
        boutonSaisir.setDisable(!matchChoisi || selection.getStatut() == StatutMatch.VALIDE);
        boutonValider.setDisable(!matchChoisi || selection.getStatut() != StatutMatch.A_VALIDER);
    }

    @FXML
    private void retour() {
        Navigateur.aller("tournois");
    }

    @FXML
    private void inscrire() {
        Taches.lancer(() -> participants.listerParType(tournoiCourant.getTypeParticipation()),
                liste -> {
                    List<Participant> inscrits = tournoiCourant.getParticipants();
                    List<Participant> disponibles = liste.stream().filter(p -> !inscrits.contains(p)).toList();
                    if (disponibles.isEmpty()) {
                        Dialogues.information("Aucun participant disponible : tous sont déjà inscrits ou il n'existe aucun "
                                + tournoiCourant.getTypeParticipation().getLibelle().toLowerCase() + " enregistré.");
                        return;
                    }
                    Dialogues.choisirParticipant("Inscrire un participant", disponibles).ifPresent(choisi ->
                            executer("Inscription impossible.", () -> tournois.inscrire(idTournoi, choisi.getId())));
                },
                erreur -> Dialogues.signalerErreur("Chargement des participants impossible.", erreur));
    }

    @FXML
    private void desinscrire() {
        Inscription selection = tableInscrits.getSelectionModel().getSelectedItem();
        if (selection == null) {
            Dialogues.information("Sélectionnez un participant dans la liste.");
            return;
        }
        if (!Dialogues.confirmer("Désinscrire « " + selection.getParticipant().getNomAffichage() + " » ?")) {
            return;
        }
        Long participantId = selection.getParticipant().getId();
        executer("Désinscription impossible.", () -> tournois.desinscrire(idTournoi, participantId));
    }

    @FXML
    private void genererMatchs() {
        if (!Dialogues.confirmer("Générer tous les matchs du tournoi ? Les inscriptions seront closes.")) {
            return;
        }
        executer("Génération des matchs impossible.", () -> tournois.genererMatchs(idTournoi));
    }

    @FXML
    private void planifier() {
        List<Participant> inscrits = tournoiCourant.getParticipants();
        if (inscrits.size() < 2) {
            Dialogues.information("Il faut au moins 2 participants inscrits pour planifier un match.");
            return;
        }
        Dialogues.planifierMatch(inscrits).ifPresent(planification ->
                executer("Planification impossible.", () -> matchs.planifier(idTournoi,
                        planification.participant1().getId(), planification.participant2().getId(),
                        planification.dateHeure(), planification.terrain())));
    }

    @FXML
    private void saisirScore() {
        Match selection = tableMatchs.getSelectionModel().getSelectedItem();
        if (selection == null) {
            return;
        }
        Dialogues.saisirScore(selection).ifPresent(score ->
                executer("Saisie du score impossible.", () -> matchs.saisirScore(selection.getId(), score.score1(), score.score2())));
    }

    @FXML
    private void validerScore() {
        Match selection = tableMatchs.getSelectionModel().getSelectedItem();
        if (selection == null) {
            return;
        }
        if (!Dialogues.confirmer("Valider le résultat du match " + selection.getCode()
                + " (" + selection.getScoreAffichage() + ") ? Le classement sera recalculé.")) {
            return;
        }
        executer("Validation impossible.", () -> matchs.validerScore(selection.getId()));
    }

    /** Action d'écriture qui ne renvoie rien (ex. inscription, validation). */
    @FunctionalInterface
    private interface Action {
        void executer() throws Exception;
    }

    /** Exécute une action d'écriture en arrière-plan puis recharge la fiche. */
    private void executer(String contexte, Action action) {
        chargement.setVisible(true);
        Taches.lancer(() -> {
            action.executer();
            return null;
        }, ignore -> {
            chargement.setVisible(false);
            charger(idTournoi);
        }, erreur -> {
            chargement.setVisible(false);
            Dialogues.signalerErreur(contexte, erreur);
        });
    }

    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setManaged(true);
        messageErreur.setVisible(true);
    }
}
