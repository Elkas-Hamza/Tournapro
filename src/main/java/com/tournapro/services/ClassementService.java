package com.tournapro.services;

import com.tournapro.depots.DepotTournoi;
import com.tournapro.enumerations.StatutMatch;
import com.tournapro.exceptions.BaseDeDonneesException;
import com.tournapro.modeles.Classement;
import com.tournapro.modeles.LigneClassement;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Participant;
import com.tournapro.modeles.Tournoi;

import java.util.HashMap;
import java.util.Map;

/**
 * Calcul des classements. Le calcul est une fonction pure : il ne lit que les matchs
 * déjà chargés, donc il se recalcule à chaque demande après une validation de score.
 */
public class ClassementService {

    private final DepotTournoi depotTournoi = new DepotTournoi();

    public Classement classer(Long tournoiId) throws BaseDeDonneesException {
        return depotTournoi.trouverParId(tournoiId)
                .map(ClassementService::calculer)
                .orElseThrow(() -> new IllegalArgumentException("Tournoi introuvable : " + tournoiId));
    }

    /**
     * Calcule le classement d'un tournoi à partir de ses matchs validés.
     * Chaque participant a une ligne (stockée dans une HashMap indexée par participant).
     */
    public static Classement calculer(Tournoi tournoi) {
        Map<Participant, LigneClassement> lignes = new HashMap<>();
        for (Participant participant : tournoi.getParticipants()) {
            lignes.put(participant, new LigneClassement(participant));
        }

        for (Match match : tournoi.getMatchs()) {
            if (match.getStatut() != StatutMatch.VALIDE
                    || match.getParticipant1() == null
                    || match.getParticipant2() == null) {
                continue;
            }
            lignes.computeIfAbsent(match.getParticipant1(), LigneClassement::new)
                    .enregistrerResultat(match.getScore1(), match.getScore2());
            lignes.computeIfAbsent(match.getParticipant2(), LigneClassement::new)
                    .enregistrerResultat(match.getScore2(), match.getScore1());
        }

        Classement classement = new Classement(tournoi);
        lignes.values().forEach(classement::ajouterLigne);
        classement.trier();
        return classement;
    }
}
