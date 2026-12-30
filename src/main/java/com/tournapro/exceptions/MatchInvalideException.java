package com.tournapro.exceptions;

/**
 * Levée lorsqu'un match ne peut pas recevoir de score ou être validé
 * (score hors limites, participant absent, match déjà validé...).
 */
public class MatchInvalideException extends Exception {

    private static final long serialVersionUID = 1L;

    public MatchInvalideException(String message) {
        super(message);
    }
}
