package com.tournapro.controleurs;

import com.tournapro.enumerations.StatutMatch;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Participant;
import com.tournapro.modeles.Tournoi;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Dessine le tableau à élimination directe : une colonne par tour, de gauche à droite,
 * jusqu'au vainqueur. Les vainqueurs sont mis en évidence.
 */
public final class ArbreTableau {

    private ArbreTableau() {
    }

    public static Node construire(Tournoi tournoi) {
        Map<Integer, List<Match>> parTour = new TreeMap<>();
        tournoi.getMatchs().forEach(m -> parTour.computeIfAbsent(m.getTour(), k -> new java.util.ArrayList<>()).add(m));

        HBox arbre = new HBox(28);
        arbre.setPadding(new Insets(8));
        for (Map.Entry<Integer, List<Match>> tour : parTour.entrySet()) {
            List<Match> matchs = tour.getValue().stream()
                    .sorted(Comparator.comparingInt(Match::getPosition))
                    .toList();
            VBox colonne = new VBox(14);
            Label titre = new Label(titreDuTour(matchs.size(), tour.getKey()));
            titre.getStyleClass().add("arbre-titre-tour");
            colonne.getChildren().add(titre);
            matchs.forEach(m -> colonne.getChildren().add(carteMatch(m)));
            arbre.getChildren().add(colonne);
        }

        Match finale = parTour.isEmpty() ? null : parTour.get(parTour.keySet().stream().max(Integer::compare).orElseThrow())
                .stream().filter(m -> m.getStatut() == StatutMatch.VALIDE).findFirst().orElse(null);
        arbre.getChildren().add(carteVainqueur(finale));
        return arbre;
    }

    private static String titreDuTour(int nombreMatchs, int numero) {
        return switch (nombreMatchs) {
            case 1 -> "FINALE";
            case 2 -> "DEMI-FINALES";
            case 4 -> "QUARTS DE FINALE";
            case 8 -> "HUITIÈMES DE FINALE";
            default -> "TOUR " + numero;
        };
    }

    private static VBox carteMatch(Match match) {
        Participant vainqueur = match.getVainqueur();
        VBox carte = new VBox(0);
        carte.getStyleClass().add("arbre-match");
        carte.setMinWidth(230);
        carte.getChildren().add(ligneParticipant(match.getNomParticipant1(), match.getScore1(), match, match.getParticipant1(), vainqueur));
        carte.getChildren().add(ligneParticipant(match.getNomParticipant2(), match.getScore2(), match, match.getParticipant2(), vainqueur));
        return carte;
    }

    private static HBox ligneParticipant(String nom, int score, Match match, Participant participant, Participant vainqueur) {
        Label nomLabel = new Label(nom);
        nomLabel.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(nomLabel, Priority.ALWAYS);
        Label scoreLabel = new Label(match.getStatut() == StatutMatch.PROGRAMME ? "-" : String.valueOf(score));
        scoreLabel.getStyleClass().add("arbre-score");

        HBox ligne = new HBox(8, nomLabel, scoreLabel);
        ligne.getStyleClass().add("arbre-ligne");
        if ("En attente".equals(nom)) {
            nomLabel.getStyleClass().add("arbre-attente");
        }
        if (vainqueur != null && vainqueur.equals(participant)) {
            ligne.getStyleClass().add("arbre-gagnant");
        }
        return ligne;
    }

    private static VBox carteVainqueur(Match finale) {
        VBox carte = new VBox(6);
        carte.getStyleClass().add("arbre-vainqueur");
        carte.setMinWidth(200);
        Label icone = new Label("VAINQUEUR");
        icone.getStyleClass().add("arbre-titre-tour");
        Label nom = new Label("À déterminer");
        nom.getStyleClass().add("arbre-vainqueur-nom");
        if (finale != null && finale.getVainqueur() != null) {
            nom.setText(finale.getVainqueur().getNomAffichage());
        }
        carte.getChildren().addAll(icone, nom, new Region());
        return carte;
    }
}
