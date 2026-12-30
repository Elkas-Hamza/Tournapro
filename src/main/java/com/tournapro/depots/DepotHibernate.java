package com.tournapro.depots;

import com.tournapro.exceptions.BaseDeDonneesException;
import com.tournapro.persistance.HibernateUtil;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;

import java.util.List;
import java.util.Optional;
import java.util.function.Function;

/**
 * Implémentation Hibernate du dépôt générique.
 *
 * <p>Principe : une session est ouverte pour chaque opération, puis fermée.
 * Les collections paresseuses (ex. les matchs d'un tournoi) sont chargées par
 * {@link #initialiser} pendant que la session est encore ouverte, afin que
 * les couches supérieures puissent les lire sans erreur.
 */
public abstract class DepotHibernate<T, ID> implements DepotGenerique<T, ID> {

    private final Class<T> classe;

    protected DepotHibernate(Class<T> classe) {
        this.classe = classe;
    }

    /** Charge les collections paresseuses de l'entité. Redéfini par les dépôts qui en ont besoin. */
    protected void initialiser(T entite) {
    }

    @Override
    @SuppressWarnings("unchecked")
    public ID enregistrer(T entite) throws BaseDeDonneesException {
        return ecrire(session -> {
            session.persist(entite);
            return (ID) session.getIdentifier(entite);
        });
    }

    @Override
    public Optional<T> trouverParId(ID id) throws BaseDeDonneesException {
        return lire(session -> {
            T entite = session.get(classe, id);
            if (entite != null) {
                initialiser(entite);
            }
            return Optional.ofNullable(entite);
        });
    }

    @Override
    public List<T> trouverTous() throws BaseDeDonneesException {
        return lire(session -> {
            List<T> liste = session.createQuery("from " + classe.getSimpleName(), classe).getResultList();
            liste.forEach(this::initialiser);
            return liste;
        });
    }

    @Override
    public <E extends Exception> void modifier(ID id, ActionEntite<T, E> action) throws BaseDeDonneesException, E {
        try (Session session = fabrique().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                T entite = session.get(classe, id);
                if (entite == null) {
                    throw new IllegalArgumentException("Élément introuvable : " + id);
                }
                initialiser(entite);
                action.appliquer(entite);
                transaction.commit();
            } catch (HibernateException e) {
                annuler(transaction);
                throw new BaseDeDonneesException("Modification impossible : " + e.getMessage(), e);
            } catch (RuntimeException e) {
                annuler(transaction);
                throw e;
            } catch (Exception e) {
                // Exception métier (type E) : on annule puis on la relance telle quelle
                annuler(transaction);
                throw (E) e;
            }
        }
    }

    @Override
    public void supprimer(ID id) throws BaseDeDonneesException {
        ecrire(session -> {
            T entite = session.get(classe, id);
            if (entite != null) {
                session.remove(entite);
            }
            return null;
        });
    }

    /** Exécute une lecture dans une session. */
    protected <R> R lire(Function<Session, R> action) throws BaseDeDonneesException {
        try (Session session = fabrique().openSession()) {
            return action.apply(session);
        } catch (HibernateException e) {
            throw new BaseDeDonneesException("Lecture impossible : " + e.getMessage(), e);
        }
    }

    /** Exécute une écriture dans une transaction, validée si tout s'est bien passé. */
    protected <R> R ecrire(Function<Session, R> action) throws BaseDeDonneesException {
        try (Session session = fabrique().openSession()) {
            Transaction transaction = session.beginTransaction();
            try {
                R resultat = action.apply(session);
                transaction.commit();
                return resultat;
            } catch (RuntimeException e) {
                annuler(transaction);
                throw e;
            }
        } catch (HibernateException e) {
            throw new BaseDeDonneesException("Écriture impossible : " + e.getMessage(), e);
        }
    }

    private static SessionFactory fabrique() {
        return HibernateUtil.getSessionFactory();
    }

    private static void annuler(Transaction transaction) {
        if (transaction != null && transaction.isActive()) {
            transaction.rollback();
        }
    }
}
