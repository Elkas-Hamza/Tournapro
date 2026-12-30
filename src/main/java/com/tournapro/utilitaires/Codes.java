package com.tournapro.utilitaires;

import java.util.Collection;

/** Génération des codes lisibles (TRN-2026-03, M-412...) à partir des codes existants. */
public final class Codes {

    private Codes() {
    }

    /**
     * Renvoie le prochain numéro disponible pour un préfixe donné.
     * Exemple : préfixe "M-" et codes {M-410, M-412} -> 413.
     */
    public static int prochainNumero(String prefixe, Collection<String> existants) {
        int maximum = existants.stream()
                .filter(code -> code != null && code.startsWith(prefixe))
                .map(code -> code.substring(prefixe.length()))
                .filter(suffixe -> suffixe.matches("\\d+"))
                .mapToInt(Integer::parseInt)
                .max()
                .orElse(0);
        return maximum + 1;
    }
}
