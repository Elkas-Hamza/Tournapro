package com.tournapro.utilitaires;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Lecture et écriture de lignes CSV au format français : séparateur point-virgule, UTF-8.
 * Les champs ne doivent pas contenir de point-virgule (pas de guillemets gérés).
 */
public final class Csv {

    public static final String SEPARATEUR = ";";

    private Csv() {
    }

    /** Découpe une ligne et supprime les espaces autour de chaque champ. */
    public static List<String> lire(String ligne) {
        List<String> champs = new ArrayList<>();
        for (String champ : ligne.split(SEPARATEUR, -1)) {
            champs.add(champ.trim());
        }
        return champs;
    }

    /** Assemble des champs en une ligne. */
    public static String ecrire(Object... champs) {
        return String.join(SEPARATEUR, Arrays.stream(champs)
                .map(c -> c == null ? "" : c.toString())
                .toList());
    }
}
