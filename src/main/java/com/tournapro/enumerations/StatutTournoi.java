package com.tournapro.enumerations;

/**
 * Cycle de vie d'un tournoi : Planifié -> Inscriptions -> En cours -> Terminé.
 */
public enum StatutTournoi {

    PLANIFIE("Planifié"),
    INSCRIPTIONS("Inscriptions"),
    EN_COURS("En cours"),
    TERMINE("Terminé");

    private final String libelle;

    StatutTournoi(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    /** Un tournoi ne peut être supprimé que tant qu'il n'a pas commencé. */
    public boolean permetSuppression() {
        return this == PLANIFIE || this == INSCRIPTIONS;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
