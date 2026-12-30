package com.tournapro.services;

import com.tournapro.enumerations.Sport;
import com.tournapro.modeles.MatchResume;

import java.util.List;
import java.util.Map;

/**
 * Données affichées sur le tableau de bord, calculées en une seule fois.
 *
 * @param totalTournois     nombre de tournois, tous statuts confondus
 * @param tournoisActifs    tournois en cours
 * @param tournoisTermines  tournois terminés
 * @param totalJoueurs      nombre de joueurs licenciés
 * @param totalEquipes      nombre d'équipes
 * @param matchsValides     matchs dont le score est validé
 * @param matchsAValider    matchs dont le score attend une validation
 * @param matchsAVenir      matchs non validés à venir
 * @param tournoisParSport  nombre de tournois par discipline
 * @param prochainsMatchs   prochains matchs programmés
 * @param derniersMatchs    derniers matchs validés (activité récente)
 */
public record ResumeTableauBord(long totalTournois,
                                long tournoisActifs,
                                long tournoisTermines,
                                long totalJoueurs,
                                long totalEquipes,
                                long matchsValides,
                                long matchsAValider,
                                long matchsAVenir,
                                Map<Sport, Long> tournoisParSport,
                                List<MatchResume> prochainsMatchs,
                                List<MatchResume> derniersMatchs) {
}
