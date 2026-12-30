package com.tournapro.enumerations;

/**
 * Les deux formats de compétition demandés dans le cahier des charges.
 */
public enum FormatTournoi {

    /** Un perdant est éliminé, le vainqueur passe au tour suivant. */
    ELIMINATION_DIRECTE("Élimination directe"),

    /** Chaque participant rencontre tous les autres ; le classement dépend des résultats. */
    CHAMPIONNAT("Championnat (toutes rencontres)");

    private final String libelle;

    FormatTournoi(String libelle) {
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
