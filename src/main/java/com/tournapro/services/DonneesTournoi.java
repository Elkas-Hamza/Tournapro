package com.tournapro.services;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.TypeParticipation;

import java.time.LocalDate;

/** Données saisies dans le formulaire de création ou de modification d'un tournoi. */
public record DonneesTournoi(String nom, String description, Sport sport, FormatTournoi format,
                             TypeParticipation typeParticipation, LocalDate dateDebut, LocalDate dateFin,
                             int capaciteMax, String lieu) {
}
