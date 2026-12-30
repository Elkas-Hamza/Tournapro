package com.tournapro.services;

/**
 * Bilan d'un participant sur l'ensemble de ses matchs validés.
 *
 * @param joues     nombre de matchs validés
 * @param victoires nombre de victoires
 * @param nuls      nombre de matchs nuls
 * @param defaites  nombre de défaites
 */
public record StatistiquesParticipant(int joues, int victoires, int nuls, int defaites) {

    /** Taux de victoire en pourcentage (0 si aucun match). */
    public double tauxVictoire() {
        return joues == 0 ? 0 : 100.0 * victoires / joues;
    }
}
