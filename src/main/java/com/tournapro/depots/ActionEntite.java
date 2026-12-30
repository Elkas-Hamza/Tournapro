package com.tournapro.depots;

/**
 * Action appliquée à une entité chargée dans une transaction.
 * Le paramètre de type {@code E} permet de laisser remonter une exception métier
 * (par exemple {@code InscriptionException}) sans l'avaler.
 *
 * @param <T> type de l'entité
 * @param <E> exception métier éventuelle
 */
@FunctionalInterface
public interface ActionEntite<T, E extends Exception> {

    void appliquer(T entite) throws E;
}
