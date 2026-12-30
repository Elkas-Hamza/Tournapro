package com.tournapro.enumerations;

/**
 * Enumération des disciplines proposées dans TournaPro.
 * Un enum permet de n'autoriser qu'un nombre fixe de valeurs (pas de texte libre).
 */
public enum Sport {

    FOOTBALL("Football"),
    FUTSAL("Futsal"),
    BASKETBALL("Basketball"),
    BASKET_3X3("Basket 3×3"),
    TENNIS("Tennis"),
    BADMINTON("Badminton"),
    VOLLEYBALL("Volleyball"),
    ECHECS("Échecs"),
    ESPORT("E-sport");

    private final String libelle;

    Sport(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
