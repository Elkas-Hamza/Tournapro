package com.tournapro.persistance;

import com.tournapro.exceptions.BaseDeDonneesException;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Ouverture des connexions JDBC directes (requêtes SQL écrites à la main).
 * Utilise les mêmes paramètres que Hibernate, lus dans hibernate.cfg.xml.
 */
public final class ConnexionJdbc {

    private ConnexionJdbc() {
    }

    /**
     * Ouvre une connexion. L'appelant doit la fermer (try-with-resources).
     *
     * @throws BaseDeDonneesException si la base est injoignable
     */
    public static Connection ouvrir() throws BaseDeDonneesException {
        try {
            return DriverManager.getConnection(
                    HibernateUtil.getPropriete("hibernate.connection.url"),
                    HibernateUtil.getPropriete("hibernate.connection.username"),
                    HibernateUtil.getPropriete("hibernate.connection.password"));
        } catch (SQLException e) {
            throw new BaseDeDonneesException("Connexion à la base de données impossible : " + e.getMessage(), e);
        }
    }
}
