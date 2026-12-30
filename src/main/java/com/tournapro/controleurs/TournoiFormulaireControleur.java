package com.tournapro.controleurs;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.TypeParticipation;
import com.tournapro.modeles.Tournoi;
import com.tournapro.services.DonneesTournoi;
import com.tournapro.services.TournoiService;
import com.tournapro.taches.Taches;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;

import java.time.LocalDate;

/**
 * Contrôleur du formulaire de tournoi. Il valide la saisie minimale puis délègue
 * les règles métier à {@link TournoiService} (et au modèle {@link Tournoi}).
 */
public class TournoiFormulaireControleur {

    private final TournoiService service = new TournoiService();
    private Long idEnModification;

    @FXML private Label titre;
    @FXML private Label messageErreur;
    @FXML private TextField champNom;
    @FXML private TextArea champDescription;
    @FXML private ComboBox<Sport> choixSport;
    @FXML private ComboBox<FormatTournoi> choixFormat;
    @FXML private ComboBox<TypeParticipation> choixParticipation;
    @FXML private Spinner<Integer> capacite;
    @FXML private DatePicker dateDebut;
    @FXML private DatePicker dateFin;
    @FXML private TextField champLieu;

    @FXML
    public void initialize() {
        choixSport.getItems().setAll(Sport.values());
        choixFormat.getItems().setAll(FormatTournoi.values());
        choixParticipation.getItems().setAll(TypeParticipation.values());
        capacite.setValueFactory(new SpinnerValueFactory.IntegerSpinnerValueFactory(2, 256, 8));
        preparerCreation();
    }

    /** Prépare le formulaire pour la création d'un tournoi. */
    public void preparerCreation() {
        idEnModification = null;
        titre.setText("Créer un nouveau tournoi");
        choixSport.setValue(Sport.TENNIS);
        choixFormat.setValue(FormatTournoi.ELIMINATION_DIRECTE);
        choixParticipation.setValue(TypeParticipation.INDIVIDUEL);
        dateDebut.setValue(LocalDate.now().plusDays(7));
        dateFin.setValue(LocalDate.now().plusDays(14));
    }

    /** Remplit le formulaire avec un tournoi existant. */
    public void preparerModification(Tournoi tournoi) {
        idEnModification = tournoi.getId();
        titre.setText("Modifier « " + tournoi.getNom() + " »");
        champNom.setText(tournoi.getNom());
        champDescription.setText(tournoi.getDescription() == null ? "" : tournoi.getDescription());
        choixSport.setValue(tournoi.getSport());
        choixFormat.setValue(tournoi.getFormat());
        choixParticipation.setValue(tournoi.getTypeParticipation());
        capacite.getValueFactory().setValue(tournoi.getCapaciteMax());
        dateDebut.setValue(tournoi.getDateDebut());
        dateFin.setValue(tournoi.getDateFin());
        champLieu.setText(tournoi.getLieu() == null ? "" : tournoi.getLieu());
    }

    @FXML
    private void enregistrer() {
        if (champNom.getText() == null || champNom.getText().isBlank()) {
            afficherErreur("Le nom du tournoi est obligatoire.");
            return;
        }
        if (dateDebut.getValue() == null || dateFin.getValue() == null) {
            afficherErreur("Les dates de début et de clôture sont obligatoires.");
            return;
        }
        if (choixSport.getValue() == null || choixFormat.getValue() == null || choixParticipation.getValue() == null) {
            afficherErreur("La discipline, le format et la participation sont obligatoires.");
            return;
        }

        DonneesTournoi donnees = new DonneesTournoi(
                champNom.getText().trim(),
                champDescription.getText(),
                choixSport.getValue(),
                choixFormat.getValue(),
                choixParticipation.getValue(),
                dateDebut.getValue(),
                dateFin.getValue(),
                capacite.getValue(),
                champLieu.getText().trim());

        messageErreur.setVisible(false);
        messageErreur.setManaged(false);
        Long id = idEnModification;
        Taches.lancer(() -> {
            if (id == null) {
                service.creer(donnees);
            } else {
                service.modifier(id, donnees);
            }
            return null;
        }, ignore -> Navigateur.aller("tournois"),
                erreur -> afficherErreur(Dialogues.messageDe(erreur)));
    }

    @FXML
    private void annuler() {
        Navigateur.aller("tournois");
    }

    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setManaged(true);
        messageErreur.setVisible(true);
    }
}
