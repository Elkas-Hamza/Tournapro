package com.tournapro.exceptions;

/**
 * Levée lorsqu'un joueur ou une équipe ne respecte pas les règles
 * (champ obligatoire manquant, membre déjà présent, capitaine absent de l'effectif...).
 */
public class ParticipantInvalideException extends Exception {

    private static final long serialVersionUID = 1L;

    public ParticipantInvalideException(String message) {
        super(message);
    }
}
