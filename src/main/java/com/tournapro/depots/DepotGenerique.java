package com.tournapro.depots;

import com.tournapro.exceptions.BaseDeDonneesException;

import java.util.List;
import java.util.Optional;

/**
 * Contrat générique d'accès aux données : une seule interface pour toutes les entités.
 *
 * <p>Concept illustré : les <b>génériques</b>. {@code T} est le type de l'entité
 * et {@code ID} le type de son identifiant. Le même contrat sert aux tournois,
 * aux participants et aux matchs.
 *
 * @param <T>  type de l'entité
 * @param <ID> type de l'identifiant
 */
public interface DepotGenerique<T, ID> {

    /** Enregistre une nouvelle entité et renvoie son identifiant. */
    ID enregistrer(T entite) throws BaseDeDonneesException;

    Optional<T> trouverParId(ID id) throws BaseDeDonneesException;

    List<T> trouverTous() throws BaseDeDonneesException;

    /**
     * Modifie une entité existante dans une transaction.
     * Si l'action lève une exception, la transaction est annulée.
     */
    <E extends Exception> void modifier(ID id, ActionEntite<T, E> action) throws BaseDeDonneesException, E;

    void supprimer(ID id) throws BaseDeDonneesException;
}
