package com.tournapro.services;

import com.tournapro.enumerations.StatutMatch;
import com.tournapro.enumerations.StatutTournoi;
import com.tournapro.exceptions.BaseDeDonneesException;
import com.tournapro.persistance.StatistiquesJdbc;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * Service des statistiques : rassemble les chiffres du tableau de bord.
 * Il ne contient ni SQL ni interface : il appelle la couche JDBC et assemble le résultat.
 */
public class StatistiquesService {

    private static final int NOMBRE_MATCHS_AFFICHES = 5;

    /**
     * Charge toutes les statistiques du tableau de bord.
     *
     * @throws BaseDeDonneesException si la base est injoignable ou si une requête échoue
     */
    public ResumeTableauBord chargerTableauBord() throws BaseDeDonneesException {
        Map<StatutTournoi, Long> tournoisParStatut = StatistiquesJdbc.compterTournoisParStatut();
        Map<StatutMatch, Long> matchsParStatut = StatistiquesJdbc.compterMatchsParStatut();

        long totalTournois = tournoisParStatut.values().stream().mapToLong(Long::longValue).sum();

        return new ResumeTableauBord(
                totalTournois,
                tournoisParStatut.get(StatutTournoi.EN_COURS),
                tournoisParStatut.get(StatutTournoi.TERMINE),
                StatistiquesJdbc.compterJoueurs(),
                StatistiquesJdbc.compterEquipes(),
                matchsParStatut.get(StatutMatch.VALIDE),
                matchsParStatut.get(StatutMatch.A_VALIDER),
                StatistiquesJdbc.compterMatchsAVenir(LocalDateTime.now()),
                StatistiquesJdbc.compterTournoisParSport(),
                StatistiquesJdbc.prochainsMatchs(LocalDateTime.now(), NOMBRE_MATCHS_AFFICHES),
                StatistiquesJdbc.derniersMatchsValides(NOMBRE_MATCHS_AFFICHES));
    }

    /** Charge les données de la page « Statistiques ». */
    public DonneesStatistiques chargerStatistiques() throws BaseDeDonneesException {
        return new DonneesStatistiques(
                StatistiquesJdbc.compterTournoisParSport(),
                StatistiquesJdbc.compterTournoisParStatut(),
                StatistiquesJdbc.compterMatchsParStatut(),
                StatistiquesJdbc.compterJoueurs(),
                StatistiquesJdbc.compterEquipes());
    }
}
