package com.tournapro.taches;

import com.tournapro.services.ResumeTableauBord;
import com.tournapro.services.StatistiquesService;
import javafx.concurrent.Task;

/**
 * Tâche JavaFX qui charge les statistiques du tableau de bord hors du thread de l'interface.
 * Le résultat est récupéré dans le contrôleur via {@code setOnSucceeded}.
 */
public class ChargementTableauBordTask extends Task<ResumeTableauBord> {

    private final StatistiquesService service;

    public ChargementTableauBordTask(StatistiquesService service) {
        this.service = service;
    }

    @Override
    protected ResumeTableauBord call() throws Exception {
        return service.chargerTableauBord();
    }
}
