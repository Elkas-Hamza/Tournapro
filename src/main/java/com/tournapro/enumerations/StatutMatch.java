package com.tournapro.enumerations;

/**
 * Cycle de vie d'un match : Programmé -> À valider (score saisi) -> Validé (score officiel).
 */
public enum StatutMatch {

    PROGRAMME("Programmé"),
    A_VALIDER("À valider"),
    VALIDE("Validé");

    private final String libelle;

    StatutMatch(String libelle) {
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
