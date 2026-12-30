package com.tournapro.exceptions;

/**
 * Levée lorsqu'une inscription à un tournoi est refusée :
 * tournoi complet, participant déjà inscrit, mauvais type de participant, tournoi commencé...
 */
public class InscriptionException extends Exception {

    private static final long serialVersionUID = 1L;

    public InscriptionException(String message) {
        super(message);
    }
}
