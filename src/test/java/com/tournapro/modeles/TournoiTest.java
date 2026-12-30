package com.tournapro.modeles;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.StatutMatch;
import com.tournapro.enumerations.TypeParticipation;
import com.tournapro.exceptions.InscriptionException;
import com.tournapro.exceptions.MatchInvalideException;
import com.tournapro.exceptions.ParticipantInvalideException;
import com.tournapro.exceptions.TournoiInvalideException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/** Tests des règles métier du modèle (sans base de données). */
class TournoiTest {

    private static Tournoi tournoiTennis(int capacite) throws TournoiInvalideException {
        return new Tournoi("TRN-2026-01", "Open de tennis", Sport.TENNIS,
                FormatTournoi.ELIMINATION_DIRECTE, TypeParticipation.INDIVIDUEL,
                LocalDate.of(2026, 12, 15), LocalDate.of(2026, 12, 30), capacite);
    }

    private static Joueur joueur(String licence, String nom) throws ParticipantInvalideException {
        return new Joueur(licence, nom, "Prénom", Sport.TENNIS, LocalDate.of(2026, 1, 1));
    }

    @Test
    void dateDeClotureAvantDebutEstRefusee() {
        TournoiInvalideException erreur = assertThrows(TournoiInvalideException.class, () ->
                new Tournoi("TRN-X", "Test", Sport.TENNIS, FormatTournoi.CHAMPIONNAT,
                        TypeParticipation.INDIVIDUEL, LocalDate.of(2026, 5, 14),
                        LocalDate.of(2026, 5, 12), 8));
        assertEquals("La date de clôture doit être postérieure à la date de début.", erreur.getMessage());
    }

    @Test
    void inscriptionRefuseeQuandLeTournoiEstComplet() throws Exception {
        Tournoi tournoi = tournoiTennis(2);
        tournoi.ajouterParticipant(joueur("LIC-1", "Moreau"), LocalDate.now());
        tournoi.ajouterParticipant(joueur("LIC-2", "Bernard"), LocalDate.now());
        Joueur troisieme = joueur("LIC-3", "Fabre");
        assertThrows(InscriptionException.class,
                () -> tournoi.ajouterParticipant(troisieme, LocalDate.now()));
    }

    @Test
    void inscriptionDoublonRefusee() throws Exception {
        Tournoi tournoi = tournoiTennis(8);
        Joueur moreau = joueur("LIC-1", "Moreau");
        tournoi.ajouterParticipant(moreau, LocalDate.now());
        assertThrows(InscriptionException.class,
                () -> tournoi.ajouterParticipant(moreau, LocalDate.now()));
    }

    @Test
    void matchValideSuitLeCycleSaisieValidation() throws Exception {
        Tournoi tournoi = tournoiTennis(8);
        Joueur moreau = joueur("LIC-1", "Moreau");
        Joueur bernard = joueur("LIC-2", "Bernard");
        tournoi.ajouterParticipant(moreau, LocalDate.now());
        tournoi.ajouterParticipant(bernard, LocalDate.now());

        Match match = new Match("M-412", tournoi, 1, 1, moreau, bernard,
                LocalDateTime.of(2026, 12, 28, 10, 30), "Court A");
        tournoi.ajouterMatch(match);
        assertEquals(StatutMatch.PROGRAMME, match.getStatut());

        match.saisirScore(6, 4);
        assertEquals(StatutMatch.A_VALIDER, match.getStatut());
        assertNull(match.getVainqueur(), "Pas de vainqueur tant que le score n'est pas validé");

        match.validerResultat();
        assertEquals(StatutMatch.VALIDE, match.getStatut());
        assertSame(moreau, match.getVainqueur());
        assertSame(bernard, match.getPerdant());
    }

    @Test
    void scoreHorsLimiteEstRefuse() throws Exception {
        Tournoi tournoi = tournoiTennis(8);
        Joueur moreau = joueur("LIC-1", "Moreau");
        Joueur bernard = joueur("LIC-2", "Bernard");
        tournoi.ajouterParticipant(moreau, LocalDate.now());
        tournoi.ajouterParticipant(bernard, LocalDate.now());
        Match match = new Match("M-1", tournoi, 1, 1, moreau, bernard, null, null);
        assertThrows(MatchInvalideException.class, () -> match.saisirScore(-1, 2));
    }

    @Test
    void equipeNeAccepteQueDesJoueursDuMemeSport() throws Exception {
        Equipe equipe = new Equipe("EQ-101", "INSA Lyon Futsal", Sport.FUTSAL, LocalDate.now());
        Joueur tennisman = joueur("LIC-9", "Moreau");
        assertThrows(ParticipantInvalideException.class, () -> equipe.ajouterMembre(tennisman));
    }

    @Test
    void capitaineNePeutPasEtreRetire() throws Exception {
        Equipe equipe = new Equipe("EQ-101", "INSA Lyon Futsal", Sport.TENNIS, LocalDate.now());
        Joueur capitaine = joueur("LIC-1", "Mercier");
        Joueur autre = joueur("LIC-2", "Chevalier");
        equipe.ajouterMembre(capitaine);
        equipe.ajouterMembre(autre);
        assertSame(capitaine, equipe.getCapitaine());
        assertThrows(ParticipantInvalideException.class, () -> equipe.retirerMembre(capitaine));
    }
}
