package com.tournapro.modeles;

import com.tournapro.enumerations.StatutMatch;

import java.time.LocalDateTime;

/**
 * Vue allégée d'un match, destinée aux tableaux de bord et aux listes.
 * Ce n'est pas une entité : elle est construite par une requête SQL qui joint
 * directement les noms des participants (joueur ou équipe).
 *
 * @param code      identifiant affiché (ex. M-412)
 * @param tournoi   nom du tournoi
 * @param nom1      nom affiché du premier participant
 * @param nom2      nom affiché du second participant
 * @param dateHeure date et heure prévues (peut être vide)
 * @param terrain   lieu de la rencontre
 * @param statut    statut du match
 * @param score1    score du premier participant
 * @param score2    score du second participant
 */
public record MatchResume(String code, String tournoi, String nom1, String nom2,
                          LocalDateTime dateHeure, String terrain, StatutMatch statut,
                          int score1, int score2) {

    /** Texte « A vs B », tel qu'affiché dans les listes. */
    public String rencontre() {
        return nom1 + " vs " + nom2;
    }

    public String scoreAffichage() {
        return statut == StatutMatch.PROGRAMME ? "-" : score1 + " - " + score2;
    }
}
