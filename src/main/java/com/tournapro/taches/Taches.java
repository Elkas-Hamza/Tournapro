package com.tournapro.taches;

import javafx.concurrent.Task;

import java.util.concurrent.Callable;
import java.util.function.Consumer;

/**
 * Raccourci pour lancer une action longue (base de données, fichiers) hors du thread JavaFX.
 * Les callbacks reçoivent le résultat ou l'erreur sur le thread de l'interface.
 */
public final class Taches {

    private Taches() {
    }

    public static <T> void lancer(Callable<T> action, Consumer<T> surSucces, Consumer<Throwable> surErreur) {
        Task<T> tache = new Task<>() {
            @Override
            protected T call() throws Exception {
                return action.call();
            }
        };
        tache.setOnSucceeded(evenement -> surSucces.accept(tache.getValue()));
        tache.setOnFailed(evenement -> surErreur.accept(tache.getException()));
        ExecuteurTaches.executer(tache);
    }
}
