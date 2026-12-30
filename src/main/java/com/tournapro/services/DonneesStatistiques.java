package com.tournapro.services;

import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.StatutMatch;
import com.tournapro.enumerations.StatutTournoi;

import java.util.Map;

/**
 * Chiffres de la page « Statistiques ».
 *
 * @param tournoisParSport   nombre de tournois par discipline
 * @param tournoisParStatut  nombre de tournois par statut
 * @param matchsParStatut    nombre de matchs par statut
 * @param joueurs            nombre de joueurs enregistrés
 * @param equipes            nombre d'équipes enregistrées
 */
public record DonneesStatistiques(Map<Sport, Long> tournoisParSport,
                                  Map<StatutTournoi, Long> tournoisParStatut,
                                  Map<StatutMatch, Long> matchsParStatut,
                                  long joueurs,
                                  long equipes) {
}
