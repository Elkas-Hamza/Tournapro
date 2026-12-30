package com.tournapro.taches;

import javafx.concurrent.Task;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Exécuteur partagé des tâches de fond.
 *
 * <p>Concept illustré : {@link ExecutorService} gère un pool de threads réutilisables.
 * Les tâches JavaFX ({@link Task}) s'y exécutent hors du thread de l'interface,
 * ce qui évite de bloquer l'écran pendant les requêtes vers la base ou les fichiers.
 */
public final class ExecuteurTaches {

    private static final AtomicInteger COMPTEUR = new AtomicInteger(1);

    /** Pool de 2 threads « démon » : ils ne bloquent pas la fermeture de l'application. */
    private static final ExecutorService POOL = Executors.newFixedThreadPool(2, runnable -> {
        Thread thread = new Thread(runnable, "tournapro-tache-" + COMPTEUR.getAndIncrement());
        thread.setDaemon(true);
        return thread;
    });

    private ExecuteurTaches() {
    }

    /** Lance une tâche en arrière-plan. Les callbacks (setOnSucceeded...) s'exécutent sur le thread JavaFX. */
    public static void executer(Task<?> tache) {
        POOL.submit(tache);
    }

    /** Arrête le pool à la fermeture de l'application. */
    public static void arreter() {
        POOL.shutdownNow();
    }
}
