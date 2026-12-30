package com.tournapro.controleurs;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.modeles.Tournoi;
import com.tournapro.services.ImportExportService;
import com.tournapro.services.RapportImport;
import com.tournapro.services.TournoiService;
import com.tournapro.taches.Taches;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;
import javafx.scene.control.TextArea;
import javafx.util.StringConverter;

import java.nio.file.Path;
import java.util.List;

/**
 * Page « Import / Export ». Les fichiers sont choisis ici, puis traités par {@link ImportExportService}
 * en arrière-plan.
 */
public class ImportExportControleur {

    private final ImportExportService importExport = new ImportExportService();
    private final TournoiService tournois = new TournoiService();

    @FXML private ProgressIndicator chargement;
    @FXML private Label messageErreur;
    @FXML private ComboBox<Tournoi> choixTournoi;
    @FXML private TextArea journal;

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
        chargerTournois();
        actualiserJournal();
    }

    private void chargerTournois() {
        Taches.lancer(tournois::lister, (List<Tournoi> liste) -> choixTournoi.getItems().setAll(liste),
                erreur -> afficherErreur("Impossible de charger les tournois : " + erreur.getMessage()));
    }

    @FXML
    private void importerJoueurs() {
        Dialogues.choisirFichierCsv(journal).ifPresent(fichier -> lancerImport(fichier, "Import des joueurs terminé",
                "Import des joueurs impossible. Vérifiez l'en-tête : nom;prenom;licence;sport",
                importExport::importerJoueurs));
    }

    @FXML
    private void importerEquipes() {
        Dialogues.choisirFichierCsv(journal).ifPresent(fichier -> lancerImport(fichier, "Import des équipes terminé",
                "Import des équipes impossible. En-tête attendu : code;nom;capitaine;club",
                importExport::importerEquipes));
    }

    @FunctionalInterface
    private interface ImportCsv {
        RapportImport importer(Path fichier) throws Exception;
    }

    private void lancerImport(Path fichier, String titre, String contexte, ImportCsv importation) {
        chargement.setVisible(true);
        Taches.lancer(() -> importation.importer(fichier), rapport -> {
            chargement.setVisible(false);
            Dialogues.afficherRapport(titre, rapport);
            actualiserJournal();
        }, erreur -> {
            chargement.setVisible(false);
            Dialogues.signalerErreur(contexte, erreur);
        });
    }

    @FXML
    private void exporterMatchs() {
        Dialogues.choisirDestination(journal, "matchs.csv", "csv").ifPresent(fichier -> executerExport(
                "Export des matchs terminé.", fichier, () -> importExport.exporterResultats(fichier)));
    }

    @FXML
    private void exporterRapport() {
        Tournoi tournoi = choixTournoi.getValue();
        if (tournoi == null) {
            Dialogues.information("Choisissez d'abord un tournoi.");
            return;
        }
        Dialogues.choisirDestination(journal, "rapport-" + tournoi.getCode() + ".txt", "txt").ifPresent(fichier ->
                executerExport("Rapport du tournoi écrit.", fichier, () -> {
                    importExport.exporterRapport(tournoi.getId(), fichier);
                    return 0;
                }));
    }

    @FXML
    private void exporterClassement() {
        Tournoi tournoi = choixTournoi.getValue();
        if (tournoi == null) {
            Dialogues.information("Choisissez d'abord un tournoi.");
            return;
        }
        if (tournoi.getFormat() != FormatTournoi.CHAMPIONNAT) {
            Dialogues.information("Le classement n'existe que pour les tournois en championnat. "
                    + "Pour un tournoi à élimination directe, exportez le rapport TXT.");
            return;
        }
        Dialogues.choisirDestination(journal, "classement-" + tournoi.getCode() + ".csv", "csv").ifPresent(fichier ->
                executerExport("Classement exporté.", fichier, () -> {
                    importExport.exporterClassement(tournoi.getId(), fichier);
                    return 0;
                }));
    }

    @FXML
    private void actualiserJournal() {
        Taches.lancer(() -> importExport.lireJournal(200), lignes -> {
            journal.setText(lignes.isEmpty() ? "Aucune opération enregistrée pour le moment." : String.join("\n", lignes));
            journal.positionCaret(journal.getText().length());
        }, erreur -> afficherErreur("Journal illisible : " + erreur.getMessage()));
    }

    @FunctionalInterface
    private interface Export {
        Object executer() throws Exception;
    }

    private void executerExport(String confirmation, Path fichier, Export export) {
        chargement.setVisible(true);
        Taches.lancer(() -> {
            export.executer();
            return fichier.getFileName().toString();
        }, nom -> {
            chargement.setVisible(false);
            Dialogues.information(confirmation + "\nFichier : " + nom);
            actualiserJournal();
        }, erreur -> {
            chargement.setVisible(false);
            Dialogues.signalerErreur("Export impossible.", erreur);
        });
    }

    private void afficherErreur(String message) {
        messageErreur.setText(message);
        messageErreur.setManaged(true);
        messageErreur.setVisible(true);
    }
}
