package com.tournapro.depots;

import com.tournapro.exceptions.BaseDeDonneesException;
import com.tournapro.modeles.Match;

import java.util.List;

/** Dépôt des matchs. */
public class DepotMatch extends DepotHibernate<Match, Long> {

    public DepotMatch() {
        super(Match.class);
    }

    /** Matchs d'un tournoi, triés par tour puis par position. */
    public List<Match> trouverParTournoi(Long tournoiId) throws BaseDeDonneesException {
        return lire(session -> session
                .createQuery("from Match m where m.tournoi.id = :id order by m.tour, m.position", Match.class)
                .setParameter("id", tournoiId)
                .getResultList());
    }
}
