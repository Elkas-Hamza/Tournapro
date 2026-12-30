package com.tournapro.services;

import com.tournapro.enumerations.Sport;

import java.time.LocalDate;

/** Données saisies pour créer ou modifier un joueur. */
public record DonneesJoueur(String licence, String nom, String prenom, Sport sport,
                            String courriel, String telephone, String club, LocalDate dateNaissance) {
}
