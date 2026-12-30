package com.tournapro.services;

import javafx.scene.Scene;

import java.io.IOException;
import java.util.prefs.BackingStoreException;
import java.util.prefs.Preferences;

/**
 * Lecture et enregistrement des paramètres (profil, thème) dans les préférences de l'utilisateur,
 * et application du thème à une scène.
 */
public class ParametresService {

    public static final String THEME_CLAIR = "clair";
    public static final String THEME_SOMBRE = "sombre";

    private static final String CSS_SOMBRE = "/css/tournapro-sombre.css";

    private static final String CLE_NOM = "profil.nom";
    private static final String CLE_COURRIEL = "profil.courriel";
    private static final String CLE_THEME = "apparence.theme";

    private final Preferences preferences = Preferences.userNodeForPackage(ParametresService.class);

    public Parametres charger() {
        return new Parametres(
                preferences.get(CLE_NOM, "Administrateur"),
                preferences.get(CLE_COURRIEL, ""),
                preferences.get(CLE_THEME, THEME_CLAIR));
    }

    public void enregistrer(Parametres parametres) throws IOException {
        preferences.put(CLE_NOM, parametres.nomAdmin());
        preferences.put(CLE_COURRIEL, parametres.courriel());
        preferences.put(CLE_THEME, parametres.theme());
        try {
            preferences.flush();
        } catch (BackingStoreException e) {
            throw new IOException("Préférences non enregistrées : " + e.getMessage(), e);
        }
    }

    /** Applique le thème enregistré (clair par défaut) à la scène. */
    public void appliquerTheme(Scene scene) {
        appliquerTheme(scene, charger().theme());
    }

    /** Applique le thème demandé à la scène, sans l'enregistrer. */
    public void appliquerTheme(Scene scene, String theme) {
        String feuille = getClass().getResource(CSS_SOMBRE).toExternalForm();
        scene.getStylesheets().remove(feuille);
        if (THEME_SOMBRE.equals(theme)) {
            scene.getStylesheets().add(feuille);
        }
    }
}
