package com.tournapro.depots;

import com.tournapro.modeles.Tournoi;

/** Dépôt des tournois. Charge les inscriptions et les matchs avec le tournoi. */
public class DepotTournoi extends DepotHibernate<Tournoi, Long> {

    public DepotTournoi() {
        super(Tournoi.class);
    }

    @Override
    protected void initialiser(Tournoi tournoi) {
        // size() force le chargement de la collection tant que la session est ouverte
        tournoi.getInscriptions().size();
        tournoi.getMatchs().size();
    }
}
