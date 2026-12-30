package com.tournapro.services;

import java.util.List;

/**
 * Bilan d'un import CSV.
 *
 * @param lignesTraitees nombre de lignes de données lues (sans l'en-tête ni les lignes vides)
 * @param lignesReussies nombre de lignes enregistrées
 * @param erreurs        messages d'erreur, un par ligne rejetée (ex. « Ligne 42 : licence manquante »)
 */
public record RapportImport(int lignesTraitees, int lignesReussies, List<String> erreurs) {
}
