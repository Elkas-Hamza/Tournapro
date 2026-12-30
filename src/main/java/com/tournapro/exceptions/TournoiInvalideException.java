package com.tournapro.exceptions;

/**
 * Levée lorsque les informations d'un tournoi sont incohérentes
 * (nom vide, dates dans le mauvais ordre, capacité insuffisante...).
 * C'est une exception vérifiée : l'appelant doit la traiter.
 */
public class TournoiInvalideException extends Exception {

    private static final long serialVersionUID = 1L;

    public TournoiInvalideException(String message) {
        super(message);
    }
}
