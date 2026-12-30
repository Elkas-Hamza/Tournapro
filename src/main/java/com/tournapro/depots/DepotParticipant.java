package com.tournapro.depots;

import com.tournapro.modeles.Equipe;
import com.tournapro.modeles.Participant;

/**
 * Dépôt des participants (joueurs et équipes).
 * Un seul dépôt couvre la hiérarchie {@link Participant} : Hibernate renvoie
 * directement des {@code Joueur} ou des {@code Equipe} selon le type stocké.
 */
public class DepotParticipant extends DepotHibernate<Participant, Long> {

    public DepotParticipant() {
        super(Participant.class);
    }

    @Override
    protected void initialiser(Participant participant) {
        if (participant instanceof Equipe equipe) {
            equipe.getMembres().size();
        }
    }
}
