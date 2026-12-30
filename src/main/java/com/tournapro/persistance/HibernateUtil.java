package com.tournapro.persistance;

import org.hibernate.SessionFactory;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.cfg.Configuration;

/**
 * Fabrique unique de sessions Hibernate (patron "singleton" : une seule SessionFactory par application).
 * La création de la SessionFactory est coûteuse : elle est faite une seule fois.
 *
 * <p>Les entités sont lues depuis les balises {@code <mapping>} de hibernate.cfg.xml.
 */
public final class HibernateUtil {

    private static final StandardServiceRegistry REGISTRE =
            new StandardServiceRegistryBuilder().configure().build();
    private static final SessionFactory SESSION_FACTORY =
            new MetadataSources(REGISTRE).buildMetadata().buildSessionFactory();
    /** Lecture seule des propriétés de connexion (mêmes valeurs que Hibernate). */
    private static final Configuration CONFIGURATION = new Configuration().configure();

    private HibernateUtil() {
    }

    public static SessionFactory getSessionFactory() {
        return SESSION_FACTORY;
    }

    /** Propriété lue dans hibernate.cfg.xml (réutilisée par la connexion JDBC). */
    public static String getPropriete(String nom) {
        return CONFIGURATION.getProperty(nom);
    }

    /** Ferme la SessionFactory à la fermeture de l'application. */
    public static void fermer() {
        if (!SESSION_FACTORY.isClosed()) {
            SESSION_FACTORY.close();
        }
    }
}
