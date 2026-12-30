package com.tournapro.persistance;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.StatutTournoi;
import com.tournapro.enumerations.TypeParticipation;
import com.tournapro.modeles.Equipe;
import com.tournapro.modeles.Joueur;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Tournoi;
import org.hibernate.Session;
import org.hibernate.Transaction;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * Tests d'intégration Hibernate et JDBC sur la base MySQL réelle.
 * Ils sont ignorés si la base n'est pas joignable (MySQL arrêté).
 * Les écritures sont faites dans une transaction annulée : la base n'est pas modifiée.
 */
class PersistanceTest {

    @BeforeAll
    static void baseDisponible() {
        boolean disponible;
        try (Connection connexion = ConnexionJdbc.ouvrir()) {
            disponible = connexion.isValid(2);
        } catch (Exception e) {
            disponible = false;
        }
        assumeTrue(disponible, "MySQL non disponible : tests de persistance ignorés.");
    }

    @Test
    void statistiquesJdbcLisentLesDonneesDeDemonstration() throws Exception {
        Map<StatutTournoi, Long> parStatut = StatistiquesJdbc.compterTournoisParStatut();
        assertTrue(parStatut.get(StatutTournoi.TERMINE) >= 1,
                "Le tournoi archivé doit être présent dans les données de démonstration");
        assertTrue(StatistiquesJdbc.compterJoueurs() >= 20);
        assertTrue(StatistiquesJdbc.compterEquipes() >= 6);
    }

    @Test
    void relationsTournoiInscriptionsMatchsEquipesSontPersistees() throws Exception {
        Session session = HibernateUtil.getSessionFactory().openSession();
        Transaction transaction = session.beginTransaction();
        try {
            LocalDate aujourdhui = LocalDate.now();

            Joueur moreau = new Joueur("LIC-TEST-1", "Moreau", "Lucas", Sport.TENNIS, aujourdhui);
            Joueur bernard = new Joueur("LIC-TEST-2", "Bernard", "Théo", Sport.TENNIS, aujourdhui);
            Joueur capitaine = new Joueur("LIC-TEST-3", "Mercier", "Hugo", Sport.FUTSAL, aujourdhui);
            session.persist(moreau);
            session.persist(bernard);
            session.persist(capitaine);

            Equipe equipe = new Equipe("EQ-TEST", "Équipe de test", Sport.FUTSAL, aujourdhui);
            equipe.ajouterMembre(capitaine);
            session.persist(equipe);

            Tournoi tournoi = new Tournoi("TRN-TEST", "Tournoi de test", Sport.TENNIS,
                    FormatTournoi.ELIMINATION_DIRECTE, TypeParticipation.INDIVIDUEL,
                    aujourdhui.plusDays(10), aujourdhui.plusDays(20), 8);
            session.persist(tournoi);
            tournoi.ajouterParticipant(moreau, aujourdhui);
            tournoi.ajouterParticipant(bernard, aujourdhui);

            Match match = new Match("M-TEST", tournoi, 1, 1, moreau, bernard,
                    LocalDateTime.now().plusDays(10), "Court test");
            tournoi.ajouterMatch(match);
            session.flush();

            assertNotNull(tournoi.getId());
            assertNotNull(match.getId());

            session.clear();
            Tournoi relu = session.get(Tournoi.class, tournoi.getId());
            assertEquals(2, relu.getInscriptions().size());
            assertEquals(1, relu.getMatchs().size());
            assertEquals(StatutTournoi.PLANIFIE, relu.getStatut());

            Equipe equipeRelue = session.get(Equipe.class, equipe.getId());
            assertEquals(1, equipeRelue.getNombreMembres());
            assertEquals("Mercier", equipeRelue.getCapitaine().getNom());
        } finally {
            transaction.rollback();
            session.close();
        }
    }
}
