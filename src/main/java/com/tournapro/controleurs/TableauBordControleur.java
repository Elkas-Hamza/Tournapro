package com.tournapro.controleurs;

import com.tournapro.modeles.MatchResume;
import com.tournapro.services.ResumeTableauBord;
import com.tournapro.services.StatistiquesService;
import com.tournapro.taches.ChargementTableauBordTask;
import com.tournapro.taches.ExecuteurTaches;
import javafx.collections.FXCollections;
import javafx.beans.property.SimpleStringProperty;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.layout.VBox;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Contrôleur du tableau de bord.
 * Il ne fait aucun calcul ni aucune requête : il lance le chargement en arrière-plan,
 * puis affiche le résultat dans les composants graphiques.
 */
public class TableauBordControleur {

    private static final Logger JOURNAL = Logger.getLogger(TableauBordControleur.class.getName());
    private static final DateTimeFormatter FORMAT_HORAIRE = DateTimeFormatter.ofPattern("dd/MM • HH:mm");

    private final StatistiquesService service = new StatistiquesService();

    @FXML private Label dateDuJour;
    @FXML private ProgressIndicator chargement;
    @FXML private Label messageErreur;

    @FXML private Label valeurTournois;
    @FXML private Label detailTournois;
    @FXML private Label valeurActifs;
    @FXML private Label detailActifs;
    @FXML private Label valeurJoueurs;
    @FXML private Label detailJoueurs;
    @FXML private Label valeurMatchsValides;
    @FXML private Label detailMatchsValides;
    @FXML private Label valeurMatchsAVenir;
    @FXML private Label detailMatchsAVenir;

    @FXML private BarChart<String, Number> graphiqueSports;
    @FXML private VBox listeActivite;

    @FXML private TableView<MatchResume> tableMatchs;
    @FXML private TableColumn<MatchResume, String> colCode;
    @FXML private TableColumn<MatchResume, String> colRencontre;
    @FXML private TableColumn<MatchResume, String> colTournoi;
    @FXML private TableColumn<MatchResume, String> colHoraire;
    @FXML private TableColumn<MatchResume, String> colTerrain;

    @FXML
    public void initialize() {
        String date = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE d MMMM yyyy", Locale.FRENCH));
        dateDuJour.setText(date.substring(0, 1).toUpperCase(Locale.FRENCH) + date.substring(1));

        colCode.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().code()));
        colRencontre.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().rencontre()));
        colTournoi.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().tournoi()));
        colHoraire.setCellValueFactory(c -> new SimpleStringProperty(formaterHoraire(c.getValue().dateHeure())));
        colTerrain.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().terrain() == null ? "-" : c.getValue().terrain()));
        tableMatchs.setPlaceholder(new Label("Aucun match programmé."));

        chargerDonnees();
    }

    /** Lance le chargement sans bloquer l'interface : le résultat arrive par les callbacks. */
    private void chargerDonnees() {
        chargement.setVisible(true);
        messageErreur.setVisible(false);
        messageErreur.setManaged(false);

        ChargementTableauBordTask tache = new ChargementTableauBordTask(service);
        tache.setOnSucceeded(evenement -> {
            chargement.setVisible(false);
            afficher(tache.getValue());
        });
        tache.setOnFailed(evenement -> {
            chargement.setVisible(false);
            Throwable erreur = tache.getException();
            JOURNAL.log(Level.SEVERE, "Chargement du tableau de bord impossible", erreur);
            afficherErreur("Impossible de charger les statistiques : " + erreur.getMessage());
        });
        ExecuteurTaches.executer(tache);
    }

    private void afficher(ResumeTableauBord resume) {
        valeurTournois.setText(String.valueOf(resume.totalTournois()));
        detailTournois.setText(resume.tournoisTermines() + " terminés");

        valeurActifs.setText(String.valueOf(resume.tournoisActifs()));
        detailActifs.setText("en cours de déroulement");

        valeurJoueurs.setText(String.valueOf(resume.totalJoueurs()));
        detailJoueurs.setText(resume.totalEquipes() + " équipes");

        valeurMatchsValides.setText(String.valueOf(resume.matchsValides()));
        detailMatchsValides.setText(resume.matchsAValider() + " à valider");

        valeurMatchsAVenir.setText(String.valueOf(resume.matchsAVenir()));
        detailMatchsAVenir.setText("matchs programmés");

        afficherGraphique(resume);
        afficherActivite(resume);
        tableMatchs.setItems(FXCollections.observableArrayList(resume.prochainsMatchs()));
    }

    /** Un histogramme : une barre par discipline ayant au moins un tournoi. */
    private void afficherGraphique(ResumeTableauBord resume) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        resume.tournoisParSport().entrySet().stream()
                .filter(entree -> entree.getValue() > 0)
                .forEach(entree -> serie.getData().add(
                        new XYChart.Data<>(entree.getKey().getLibelle(), entree.getValue())));
        graphiqueSports.getData().setAll(serie);
    }

    private void afficherActivite(ResumeTableauBord resume) {
        listeActivite.getChildren().clear();
        if (resume.derniersMatchs().isEmpty()) {
            Label vide = new Label("Aucun score validé pour le moment.");
            vide.getStyleClass().add("activite-detail");
            listeActivite.getChildren().add(vide);
            return;
        }
        resume.derniersMatchs().forEach(match -> {
            Label titre = new Label("Score validé pour le match " + match.code()
                    + " (" + match.scoreAffichage() + ")");
            titre.getStyleClass().add("activite-titre");
            Label detail = new Label(match.rencontre() + " • " + match.tournoi());
            detail.getStyleClass().add("activite-detail");
            listeActivite.getChildren().add(new VBox(2, titre, detail));
        });
    }

    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setManaged(true);
        messageErreur.setVisible(true);
    }

    private static String formaterHoraire(LocalDateTime dateHeure) {
        return dateHeure == null ? "-" : dateHeure.format(FORMAT_HORAIRE);
    }
}
