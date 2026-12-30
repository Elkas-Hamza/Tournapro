package com.tournapro.services;

import com.tournapro.enumerations.Sport;

import java.time.LocalDate;
import java.util.List;

/**
 * Une ligne du palmarès des tournois terminés.
 *
 * @param code            code du tournoi
 * @param nom             nom du tournoi
 * @param sport           discipline
 * @param vainqueur       nom du vainqueur (vide si indéterminé)
 * @param finaliste       nom du finaliste (vide si indéterminé)
 * @param dateCloture     date de fin du tournoi
 * @param classementFinal noms des participants, du premier au dernier
 */
public record LigneHistorique(String code, String nom, Sport sport, String vainqueur, String finaliste,
                              LocalDate dateCloture, List<String> classementFinal) {
}
