package com.tournapro.services;

/**
 * Paramètres de l'application.
 *
 * @param nomAdmin  nom de l'administrateur affiché dans le profil
 * @param courriel  courriel de l'administrateur
 * @param theme     {@link ParametresService#THEME_CLAIR} ou {@link ParametresService#THEME_SOMBRE}
 */
public record Parametres(String nomAdmin, String courriel, String theme) {
}
