package com.tournapro.utilitaires;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/** Formats d'affichage des dates, identiques dans toute l'application. */
public final class Formats {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORAIRE = DateTimeFormatter.ofPattern("dd/MM • HH:mm");

    private Formats() {
    }

    /** Ex. 15/12/2026, ou « - » si la date est absente. */
    public static String date(LocalDate date) {
        return date == null ? "-" : date.format(DATE);
    }

    /** Ex. 28/12 • 14:30, ou « - » si la date est absente. */
    public static String horaire(LocalDateTime dateHeure) {
        return dateHeure == null ? "-" : dateHeure.format(HORAIRE);
    }
}
