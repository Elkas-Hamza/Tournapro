package com.tournapro.exceptions;

/**
 * Levée lorsqu'un accès à la base de données échoue (connexion refusée, requête invalide...).
 * Les exceptions techniques (SQLException, HibernateException) sont encapsulées ici
 * pour que les couches supérieures n'aient pas à connaître JDBC ou Hibernate.
 */
public class BaseDeDonneesException extends Exception {

    private static final long serialVersionUID = 1L;

    public BaseDeDonneesException(String message, Throwable cause) {
        super(message, cause);
    }
}
