package com.tournapro.controleurs;

import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.StatutMatch;
import com.tournapro.services.DonneesStatistiques;
import com.tournapro.services.StatistiquesService;
import com.tournapro.taches.Taches;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressIndicator;

import java.util.Map;

/** Page « Statistiques » : chiffres clés et graphiques JavaFX. */
public class StatistiquesControleur {

    private final StatistiquesService service = new StatistiquesService();

    @FXML private ProgressIndicator chargement;
    @FXML private Label messageErreur;
    @FXML private Label valeurJoueurs;
    @FXML private Label valeurEquipes;
    @FXML private Label valeurTournois;
    @FXML private Label valeurMatchsValides;
    @FXML private PieChart graphiqueSports;
    @FXML private BarChart<String, Number> graphiqueMatchs;
    @FXML private BarChart<String, Number> graphiqueTournois;

    @FXML
    public void initialize() {
        chargement.setVisible(true);
        Taches.lancer(service::chargerStatistiques, this::afficher,
                erreur -> {
                    chargement.setVisible(false);
                    messageErreur.setText("Statistiques indisponibles : " + erreur.getMessage());
                    messageErreur.setManaged(true);
                    messageErreur.setVisible(true);
                });
    }

    private void afficher(DonneesStatistiques donnees) {
        chargement.setVisible(false);
        valeurJoueurs.setText(String.valueOf(donnees.joueurs()));
        valeurEquipes.setText(String.valueOf(donnees.equipes()));
        long totalTournois = donnees.tournoisParStatut().values().stream().mapToLong(Long::longValue).sum();
        valeurTournois.setText(String.valueOf(totalTournois));
        valeurMatchsValides.setText(String.valueOf(donnees.matchsParStatut().getOrDefault(StatutMatch.VALIDE, 0L)));

        graphiqueSports.setData(FXCollections.observableArrayList(
                donnees.tournoisParSport().entrySet().stream()
                        .filter(e -> e.getValue() > 0)
                        .map(e -> new PieChart.Data(libelleSport(e.getKey()), e.getValue()))
                        .toList()));

        remplir(graphiqueMatchs, donnees.matchsParStatut().entrySet().stream()
                .map(e -> Map.entry(e.getKey().getLibelle(), (Number) e.getValue()))
                .toList());
        remplir(graphiqueTournois, donnees.tournoisParStatut().entrySet().stream()
                .map(e -> Map.entry(e.getKey().getLibelle(), (Number) e.getValue()))
                .toList());
    }

    private static String libelleSport(Sport sport) {
        return sport.getLibelle();
    }

    private static void remplir(BarChart<String, Number> graphique, java.util.List<Map.Entry<String, Number>> valeurs) {
        XYChart.Series<String, Number> serie = new XYChart.Series<>();
        for (Map.Entry<String, Number> valeur : valeurs) {
            serie.getData().add(new XYChart.Data<>(valeur.getKey(), valeur.getValue()));
        }
        graphique.getData().setAll(serie);
    }
}
