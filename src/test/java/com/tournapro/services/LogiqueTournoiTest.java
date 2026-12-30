package com.tournapro.services;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.StatutMatch;
import com.tournapro.enumerations.TypeParticipation;
import com.tournapro.exceptions.MatchInvalideException;
import com.tournapro.modeles.Classement;
import com.tournapro.modeles.Joueur;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Tournoi;
import com.tournapro.utilitaires.Codes;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests de la logique pure : génération des tableaux, progression, classement, codes. */
class LogiqueTournoiTest {

    private static Tournoi tournoi(FormatTournoi format, int joueurs) throws Exception {
        Tournoi tournoi = new Tournoi("TRN-TEST", "Test", Sport.TENNIS, format, TypeParticipation.INDIVIDUEL,
                LocalDate.of(2027, 1, 10), LocalDate.of(2027, 1, 20), 32);
        tournoi.setLieu("Court 1");
        for (int i = 1; i <= joueurs; i++) {
            tournoi.ajouterParticipant(new Joueur("LIC-" + i, "Joueur" + i, "Prenom", Sport.TENNIS,
                    LocalDate.now()), LocalDate.now());
        }
        return tournoi;
    }

    @Test
    void eliminationDirecteHuitJoueursDonneSeptMatchsSurTroisTours() throws Exception {
        Tournoi tournoi = tournoi(FormatTournoi.ELIMINATION_DIRECTE, 8);
        List<Match> matchs = new GenerateurTournoi().genererMatchs(tournoi, 1);
        assertEquals(7, matchs.size());
        assertEquals(4, matchs.stream().filter(m -> m.getTour() == 1).count());
        assertEquals(2, matchs.stream().filter(m -> m.getTour() == 2).count());
        assertEquals(1, matchs.stream().filter(m -> m.getTour() == 3).count());
        // Le premier tour a deux participants, les tours suivants sont vides
        assertTrue(matchs.stream().filter(m -> m.getTour() == 1)
                .allMatch(m -> m.getParticipant1() != null && m.getParticipant2() != null));
        assertTrue(matchs.stream().filter(m -> m.getTour() > 1)
                .allMatch(m -> m.getParticipant1() == null && m.getParticipant2() == null));
        assertEquals("M-1", matchs.get(0).getCode());
    }

    @Test
    void eliminationDirecteRefuseUnNombreNonPuissanceDeDeux() throws Exception {
        Tournoi tournoi = tournoi(FormatTournoi.ELIMINATION_DIRECTE, 3);
        assertThrows(MatchInvalideException.class, () -> new GenerateurTournoi().genererMatchs(tournoi, 1));
    }

    @Test
    void championnatQuatreEquipesDonneSixRencontresDistinctes() throws Exception {
        Tournoi tournoi = tournoi(FormatTournoi.CHAMPIONNAT, 4);
        List<Match> matchs = new GenerateurTournoi().genererMatchs(tournoi, 1);
        assertEquals(6, matchs.size());
        long paires = matchs.stream()
                .map(m -> List.of(m.getParticipant1().getCode(), m.getParticipant2().getCode()).stream().sorted().toList())
                .distinct().count();
        assertEquals(6, paires, "Chaque paire ne doit apparaître qu'une fois");
    }

    @Test
    void championnatCinqParticipantsDonneDixRencontres() throws Exception {
        Tournoi tournoi = tournoi(FormatTournoi.CHAMPIONNAT, 5);
        assertEquals(10, new GenerateurTournoi().genererMatchs(tournoi, 1).size());
    }

    @Test
    void vainqueurAvanceDansLeTableau() throws Exception {
        Tournoi tournoi = tournoi(FormatTournoi.ELIMINATION_DIRECTE, 4);
        List<Match> matchs = new GenerateurTournoi().genererMatchs(tournoi, 1);
        for (Match m : matchs) {
            tournoi.ajouterMatch(m);
        }
        Match premier = tournoi.getMatchs().stream().filter(m -> m.getTour() == 1 && m.getPosition() == 1)
                .findFirst().orElseThrow();
        premier.saisirScore(6, 2);
        premier.validerResultat();
        MatchService.avancerVainqueur(tournoi, premier);

        Match finale = tournoi.getMatchs().stream().filter(m -> m.getTour() == 2).findFirst().orElseThrow();
        assertSame(premier.getParticipant1(), finale.getParticipant1());
        assertNull(finale.getParticipant2(), "Le second emplacement attend le vainqueur du second match");
        assertEquals(StatutMatch.VALIDE, premier.getStatut());
    }

    @Test
    void classementAttribueLesPointsEtTrieLesLignes() throws Exception {
        Tournoi tournoi = tournoi(FormatTournoi.CHAMPIONNAT, 3);
        List<Joueur> joueurs = new ArrayList<>();
        tournoi.getParticipants().forEach(p -> joueurs.add((Joueur) p));
        Match a = new Match("M-1", tournoi, 1, 1, joueurs.get(0), joueurs.get(1), null, null);
        Match b = new Match("M-2", tournoi, 1, 2, joueurs.get(0), joueurs.get(2), null, null);
        tournoi.ajouterMatch(a);
        tournoi.ajouterMatch(b);
        a.saisirScore(3, 1);
        a.validerResultat();
        b.saisirScore(0, 0);
        b.validerResultat();

        Classement classement = ClassementService.calculer(tournoi);
        assertEquals(joueurs.get(0), classement.getLeader().getParticipant());
        assertEquals(4, classement.getLeader().getPoints(), "Victoire (3) + nul (1)");
        assertEquals(1, classement.getLeader().getPosition());
    }

    @Test
    void codesSuivantsSontCalculesDepuisLesExistants() {
        assertEquals(413, Codes.prochainNumero("M-", List.of("M-410", "M-412", "TRN-2026-01")));
        assertEquals(1, Codes.prochainNumero("M-", List.of()));
    }
}
