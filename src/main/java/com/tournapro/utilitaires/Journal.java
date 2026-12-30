package com.tournapro.utilitaires;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Journal des opérations sauvegardé dans un fichier texte (imports, exports, erreurs).
 * Le fichier est ajouté à chaque écriture : aucune information n'est perdue entre deux lancements.
 */
public final class Journal {

    private static final Path FICHIER = Path.of("journaux", "tournapro.log");
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private Journal() {
    }

    /** Chemin du fichier journal (dossier « journaux » à côté de l'application). */
    public static Path fichier() {
        return FICHIER;
    }

    public static void information(String message) {
        ecrire("INFO", message);
    }

    public static void erreur(String message) {
        ecrire("ERREUR", message);
    }

    private static synchronized void ecrire(String niveau, String message) {
        String ligne = LocalDateTime.now().format(FORMAT) + " [" + niveau + "] " + message;
        try {
            Files.createDirectories(FICHIER.getParent());
            try (BufferedWriter ecrivain = Files.newBufferedWriter(FICHIER, StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND)) {
                ecrivain.write(ligne);
                ecrivain.newLine();
            }
        } catch (IOException e) {
            // Le journal ne doit jamais bloquer l'application : on signale seulement l'échec
            System.err.println("Journal indisponible : " + e.getMessage());
        }
    }
}
