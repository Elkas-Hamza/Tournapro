package com.tournapro.services;

import com.tournapro.enumerations.Sport;

/** Données saisies pour créer ou modifier une équipe. */
public record DonneesEquipe(String code, String nom, Sport sport, String club) {
}
