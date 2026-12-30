package com.tournapro.enumerations;

/**
 * Indique si un tournoi accepte des joueurs seuls ou des équipes.
 */
public enum TypeParticipation {

    INDIVIDUEL("Individuel"),
    EQUIPE("Équipe");

    private final String libelle;

    TypeParticipation(String libelle) {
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
