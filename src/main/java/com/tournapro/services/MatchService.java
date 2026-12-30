package com.tournapro.services;

import com.tournapro.depots.DepotMatch;
import com.tournapro.depots.DepotParticipant;
import com.tournapro.depots.DepotTournoi;
import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.StatutMatch;
import com.tournapro.enumerations.StatutTournoi;
import com.tournapro.exceptions.BaseDeDonneesException;
import com.tournapro.exceptions.MatchInvalideException;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Participant;
import com.tournapro.modeles.Tournoi;
import com.tournapro.utilitaires.Codes;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Logique métier des matchs : planification, saisie des scores, validation,
 * et progression automatique des vainqueurs dans le tableau.
 */
public class MatchService {

    private final DepotMatch depotMatch = new DepotMatch();
    private final DepotTournoi depotTournoi = new DepotTournoi();
    private final DepotParticipant depotParticipant = new DepotParticipant();

    public List<Match> lister() throws BaseDeDonneesException {
        return depotMatch.trouverTous();
    }

    public List<Match> listerParTournoi(Long tournoiId) throws BaseDeDonneesException {
        return depotMatch.trouverParTournoi(tournoiId);
    }

    /** Enregistre un score en attente de validation (statut « À valider »). */
    public void saisirScore(Long matchId, int score1, int score2) throws MatchInvalideException, BaseDeDonneesException {
        Long tournoiId = trouverMatch(matchId).getTournoi().getId();
        depotTournoi.modifier(tournoiId, tournoi -> {
            Match match = trouverDansTournoi(tournoi, matchId);
            if (tournoi.getFormat() == FormatTournoi.ELIMINATION_DIRECTE && score1 == score2) {
                throw new MatchInvalideException("Pas de match nul en élimination directe : un vainqueur est obligatoire.");
            }
            match.saisirScore(score1, score2);
        });
    }

    /**
     * Valide le score : il devient officiel, le vainqueur avance dans le tableau
     * et le tournoi passe « Terminé » quand tous ses matchs sont validés.
     */
    public void validerScore(Long matchId) throws MatchInvalideException, BaseDeDonneesException {
        Long tournoiId = trouverMatch(matchId).getTournoi().getId();
        depotTournoi.modifier(tournoiId, tournoi -> {
            Match match = trouverDansTournoi(tournoi, matchId);
            match.validerResultat();
            avancerVainqueur(tournoi, match);
            boolean tousValides = !tournoi.getMatchs().isEmpty() && tournoi.getMatchs().stream()
                    .allMatch(m -> m.getStatut() == StatutMatch.VALIDE);
            if (tousValides) {
                tournoi.setStatut(StatutTournoi.TERMINE);
            }
        });
    }

    /**
     * Planifie un match supplémentaire entre deux participants inscrits.
     *
     * @throws MatchInvalideException si les participants sont identiques ou non inscrits
     */
    public void planifier(Long tournoiId, Long participant1Id, Long participant2Id,
                          LocalDateTime dateHeure, String terrain) throws MatchInvalideException, BaseDeDonneesException {
        if (participant1Id.equals(participant2Id)) {
            throw new MatchInvalideException("Un participant ne peut pas jouer contre lui-même.");
        }
        Participant premier = trouverParticipant(participant1Id);
        Participant second = trouverParticipant(participant2Id);
        String code = "M-" + Codes.prochainNumero("M-", depotMatch.trouverTous().stream().map(Match::getCode).toList());

        depotTournoi.modifier(tournoiId, tournoi -> {
            int tour = tournoi.getMatchs().stream().mapToInt(Match::getTour).max().orElse(1);
            int position = (int) tournoi.getMatchs().stream().filter(m -> m.getTour() == tour).count() + 1;
            tournoi.ajouterMatch(new Match(code, tournoi, tour, position, premier, second,
                    dateHeure, terrain));
        });
    }

    /**
     * En élimination directe, le vainqueur d'un match remplace l'emplacement vide du match suivant :
     * les matchs de position impaire alimentent le premier participant, les autres le second.
     */
    public static void avancerVainqueur(Tournoi tournoi, Match match) {
        if (tournoi.getFormat() != FormatTournoi.ELIMINATION_DIRECTE) {
            return;
        }
        Participant vainqueur = match.getVainqueur();
        if (vainqueur == null) {
            return;
        }
        int tourSuivant = match.getTour() + 1;
        int positionSuivante = (match.getPosition() + 1) / 2;
        tournoi.getMatchs().stream()
                .filter(m -> m.getTour() == tourSuivant && m.getPosition() == positionSuivante)
                .findFirst()
                .ifPresent(suivant -> {
                    if (match.getPosition() % 2 == 1) {
                        suivant.setParticipant1(vainqueur);
                    } else {
                        suivant.setParticipant2(vainqueur);
                    }
                });
    }

    private Match trouverMatch(Long id) throws MatchInvalideException, BaseDeDonneesException {
        return depotMatch.trouverParId(id)
                .orElseThrow(() -> new MatchInvalideException("Match introuvable."));
    }

    private Participant trouverParticipant(Long id) throws MatchInvalideException, BaseDeDonneesException {
        return depotParticipant.trouverParId(id)
                .orElseThrow(() -> new MatchInvalideException("Participant introuvable."));
    }

    private static Match trouverDansTournoi(Tournoi tournoi, Long matchId) throws MatchInvalideException {
        return tournoi.getMatchs().stream()
                .filter(m -> matchId.equals(m.getId()))
                .findFirst()
                .orElseThrow(() -> new MatchInvalideException("Ce match n'appartient pas au tournoi."));
    }
}
