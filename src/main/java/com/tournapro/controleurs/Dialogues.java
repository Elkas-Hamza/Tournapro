package com.tournapro.controleurs;

import com.tournapro.enumerations.Sport;
import com.tournapro.modeles.Equipe;
import com.tournapro.modeles.Joueur;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Participant;
import com.tournapro.services.DonneesEquipe;
import com.tournapro.services.DonneesJoueur;
import javafx.collections.FXCollections;
import javafx.geometry.Insets;
import javafx.stage.FileChooser;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;

import java.io.File;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Boîtes de dialogue réutilisables : confirmations, messages d'erreur et formulaires courts. */
public final class Dialogues {

    private static final Logger JOURNAL = Logger.getLogger(Dialogues.class.getName());

    /** Score saisi pour un match. */
    public record Score(int score1, int score2) {
    }

    /** Données d'un match planifié manuellement. */
    public record Planification(Participant participant1, Participant participant2,
                                LocalDateTime dateHeure, String terrain) {
    }

    private Dialogues() {
    }

    public static boolean confirmer(String message) {
        Alert alerte = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.OK, ButtonType.CANCEL);
        alerte.setHeaderText(null);
        return alerte.showAndWait().filter(bouton -> bouton == ButtonType.OK).isPresent();
    }

    public static void information(String message) {
        Alert alerte = new Alert(Alert.AlertType.INFORMATION, message, ButtonType.OK);
        alerte.setHeaderText(null);
        alerte.showAndWait();
    }

    /** Bilan d'un import : nombre de lignes réussies et liste des erreurs. */
    public static void afficherRapport(String titre, com.tournapro.services.RapportImport rapport) {
        String texte = rapport.lignesReussies() + " ligne(s) importée(s) sur " + rapport.lignesTraitees() + ".";
        if (!rapport.erreurs().isEmpty()) {
            texte += "\n\nLignes ignorées :\n" + String.join("\n", rapport.erreurs());
        }
        information(titre + "\n\n" + texte);
    }

    /** Journalise l'erreur et l'affiche à l'utilisateur. */
    public static void signalerErreur(String contexte, Throwable erreur) {
        JOURNAL.log(Level.SEVERE, contexte, erreur);
        Alert alerte = new Alert(Alert.AlertType.ERROR, contexte + "\n\n" + messageDe(erreur), ButtonType.OK);
        alerte.setHeaderText(null);
        alerte.showAndWait();
    }

    static String messageDe(Throwable erreur) {
        if (erreur == null) {
            return "Erreur inconnue.";
        }
        return erreur.getMessage() == null ? erreur.getClass().getSimpleName() : erreur.getMessage();
    }

    public static Optional<Score> saisirScore(Match match) {
        Spinner<Integer> score1 = new Spinner<>(0, 999, match.getScore1());
        Spinner<Integer> score2 = new Spinner<>(0, 999, match.getScore2());
        score1.setEditable(true);
        score2.setEditable(true);

        GridPane grille = grille();
        grille.add(new Label(match.getNomParticipant1()), 0, 0);
        grille.add(score1, 1, 0);
        grille.add(new Label("contre"), 0, 1);
        grille.add(new Label(match.getNomParticipant2()), 0, 2);
        grille.add(score2, 1, 2);

        Dialog<Score> dialogue = dialogue("Saisir le score", "Match " + match.getCode(), grille);
        dialogue.setResultConverter(bouton -> bouton == ButtonType.OK
                ? new Score(score1.getValue(), score2.getValue())
                : null);
        return dialogue.showAndWait();
    }

    public static Optional<Participant> choisirParticipant(String titre, List<? extends Participant> options) {
        ComboBox<Participant> choix = new ComboBox<>(FXCollections.observableArrayList(options));
        choix.setPrefWidth(320);
        GridPane grille = grille();
        grille.add(new Label("Participant"), 0, 0);
        grille.add(choix, 1, 0);

        Dialog<Participant> dialogue = dialogue(titre, null, grille);
        dialogue.setResultConverter(bouton -> bouton == ButtonType.OK ? choix.getValue() : null);
        return dialogue.showAndWait().filter(p -> p != null);
    }

    /**
     * Formulaire de planification d'un match entre deux inscrits.
     * Renvoie {@code null} si l'heure saisie n'est pas valide.
     */
    public static Optional<Planification> planifierMatch(List<Participant> inscrits) {
        ComboBox<Participant> choix1 = new ComboBox<>(FXCollections.observableArrayList(inscrits));
        ComboBox<Participant> choix2 = new ComboBox<>(FXCollections.observableArrayList(inscrits));
        DatePicker date = new DatePicker(LocalDate.now());
        TextField heure = new TextField("14:00");
        TextField terrain = new TextField();
        choix1.setPrefWidth(320);
        choix2.setPrefWidth(320);

        GridPane grille = grille();
        grille.add(new Label("Participant 1"), 0, 0);
        grille.add(choix1, 1, 0);
        grille.add(new Label("Participant 2"), 0, 1);
        grille.add(choix2, 1, 1);
        grille.add(new Label("Date"), 0, 2);
        grille.add(date, 1, 2);
        grille.add(new Label("Heure (HH:mm)"), 0, 3);
        grille.add(heure, 1, 3);
        grille.add(new Label("Terrain"), 0, 4);
        grille.add(terrain, 1, 4);

        Dialog<Planification> dialogue = dialogue("Planifier un match", null, grille);
        dialogue.setResultConverter(bouton -> {
            if (bouton != ButtonType.OK) {
                return null;
            }
            try {
                LocalDateTime dateHeure = LocalDateTime.of(date.getValue(), LocalTime.parse(heure.getText().trim()));
                return new Planification(choix1.getValue(), choix2.getValue(), dateHeure, terrain.getText().trim());
            } catch (RuntimeException e) {
                signalerErreur("Heure invalide : utilisez le format HH:mm.", e);
                return null;
            }
        });
        return dialogue.showAndWait().filter(p -> p.participant1() != null && p.participant2() != null);
    }

    public static Optional<DonneesJoueur> formulaireJoueur(Joueur existant) {
        TextField licence = new TextField(existant == null ? "" : existant.getLicence());
        TextField nom = new TextField(existant == null ? "" : existant.getNom());
        TextField prenom = new TextField(existant == null ? "" : existant.getPrenom());
        ComboBox<Sport> sport = new ComboBox<>(FXCollections.observableArrayList(Sport.values()));
        sport.setValue(existant == null ? Sport.TENNIS : existant.getSport());
        TextField courriel = new TextField(existant == null ? "" : valeur(existant.getCourriel()));
        TextField telephone = new TextField(existant == null ? "" : valeur(existant.getTelephone()));
        TextField club = new TextField(existant == null ? "" : valeur(existant.getClub()));
        DatePicker naissance = new DatePicker(existant == null ? null : existant.getDateNaissance());

        GridPane grille = grille();
        ajouterLigne(grille, 0, "Numéro de licence *", licence);
        ajouterLigne(grille, 1, "Nom *", nom);
        ajouterLigne(grille, 2, "Prénom *", prenom);
        ajouterLigne(grille, 3, "Sport *", sport);
        ajouterLigne(grille, 4, "Courriel", courriel);
        ajouterLigne(grille, 5, "Téléphone", telephone);
        ajouterLigne(grille, 6, "Club", club);
        ajouterLigne(grille, 7, "Date de naissance", naissance);

        Dialog<DonneesJoueur> dialogue = dialogue(existant == null ? "Ajouter un joueur" : "Modifier le joueur", null, grille);
        dialogue.setResultConverter(bouton -> bouton == ButtonType.OK
                ? new DonneesJoueur(licence.getText(), nom.getText(), prenom.getText(), sport.getValue(),
                courriel.getText(), telephone.getText(), club.getText(), naissance.getValue())
                : null);
        return dialogue.showAndWait();
    }

    public static Optional<DonneesEquipe> formulaireEquipe(Equipe existante) {
        TextField code = new TextField(existante == null ? "" : existante.getCode());
        TextField nom = new TextField(existante == null ? "" : existante.getNom());
        ComboBox<Sport> sport = new ComboBox<>(FXCollections.observableArrayList(Sport.values()));
        sport.setValue(existante == null ? Sport.FUTSAL : existante.getSport());
        TextField club = new TextField(existante == null ? "" : valeur(existante.getClub()));

        GridPane grille = grille();
        ajouterLigne(grille, 0, "Code d'équipe *", code);
        ajouterLigne(grille, 1, "Nom *", nom);
        ajouterLigne(grille, 2, "Sport *", sport);
        ajouterLigne(grille, 3, "Club", club);

        Dialog<DonneesEquipe> dialogue = dialogue(existante == null ? "Nouvelle équipe" : "Modifier l'équipe", null, grille);
        dialogue.setResultConverter(bouton -> bouton == ButtonType.OK
                ? new DonneesEquipe(code.getText(), nom.getText(), sport.getValue(), club.getText())
                : null);
        return dialogue.showAndWait();
    }

    /** Choix d'un joueur à ajouter à une équipe ou à désigner capitaine. */
    public static Optional<Joueur> choisirJoueur(String titre, List<Joueur> joueurs) {
        return choisirParticipant(titre, joueurs).map(p -> (Joueur) p);
    }

    /** Ouvre le sélecteur de fichier CSV ; renvoie vide si l'utilisateur annule. */
    public static Optional<Path> choisirFichierCsv(javafx.scene.Node source) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Choisir un fichier CSV");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Fichiers CSV", "*.csv"));
        return Optional.ofNullable(chooser.showOpenDialog(source.getScene().getWindow())).map(File::toPath);
    }

    /** Ouvre le sélecteur d'enregistrement ; renvoie vide si l'utilisateur annule. */
    public static Optional<Path> choisirDestination(javafx.scene.Node source, String nomSuggere, String extension) {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Enregistrer sous");
        chooser.setInitialFileName(nomSuggere);
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(extension.toUpperCase(Locale.FRENCH), "*." + extension));
        return Optional.ofNullable(chooser.showSaveDialog(source.getScene().getWindow())).map(File::toPath);
    }

    private static <R> Dialog<R> dialogue(String titre, String entete, GridPane contenu) {
        Dialog<R> dialogue = new Dialog<>();
        dialogue.setTitle(titre);
        dialogue.setHeaderText(entete);
        dialogue.getDialogPane().setContent(contenu);
        dialogue.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);
        dialogue.getDialogPane().getStylesheets().add(
                Dialogues.class.getResource("/css/tournapro.css").toExternalForm());
        return dialogue;
    }

    private static GridPane grille() {
        GridPane grille = new GridPane();
        grille.setHgap(12);
        grille.setVgap(10);
        grille.setPadding(new Insets(16));
        return grille;
    }

    private static void ajouterLigne(GridPane grille, int ligne, String libelle, javafx.scene.Node champ) {
        grille.add(new Label(libelle), 0, ligne);
        grille.add(champ, 1, ligne);
    }

    private static String valeur(String texte) {
        return texte == null ? "" : texte;
    }
}
