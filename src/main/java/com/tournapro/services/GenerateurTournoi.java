package com.tournapro.services;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.exceptions.MatchInvalideException;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Participant;
import com.tournapro.modeles.Tournoi;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Génère automatiquement les matchs d'un tournoi selon son format.
 *
 * <ul>
 *   <li><b>Élimination directe</b> : tableau complet. Le premier tour contient les vrais
 *       duels ; les tours suivants sont créés vides et se remplissent avec les vainqueurs.</li>
 *   <li><b>Championnat</b> : méthode du « cercle » : chaque participant rencontre tous les autres une fois.</li>
 * </ul>
 */
public class GenerateurTournoi {

    /**
     * Un tour du tableau (classe imbriquée utilitaire).
     *
     * @param numero  numéro du tour (1 = premier tour)
     * @param matchs  matchs du tour
     */
    public record Tour(int numero, List<Match> matchs) {
    }

    /**
     * Crée la liste des matchs du tournoi, sans les enregistrer.
     *
     * @param tournoi        tournoi dont les participants sont inscrits
     * @param premierNumero  numéro à partir duquel attribuer les codes M-xxx
     * @throws MatchInvalideException si les matchs existent déjà ou si le nombre de participants ne convient pas
     */
    public List<Match> genererMatchs(Tournoi tournoi, int premierNumero) throws MatchInvalideException {
        if (!tournoi.getMatchs().isEmpty()) {
            throw new MatchInvalideException("Les matchs de ce tournoi ont déjà été générés.");
        }
        List<Participant> participants = tournoi.getParticipants();
        if (participants.size() < 2) {
            throw new MatchInvalideException("Au moins 2 participants sont nécessaires pour générer les matchs.");
        }

        List<Tour> tours = tournoi.getFormat() == FormatTournoi.ELIMINATION_DIRECTE
                ? eliminationDirecte(tournoi, participants)
                : championnat(tournoi, participants);

        List<Match> resultat = new ArrayList<>();
        int numero = premierNumero;
        for (Tour tour : tours) {
            for (Match match : tour.matchs()) {
                match.setCode("M-" + numero++);
                resultat.add(match);
            }
        }
        return resultat;
    }

    private List<Tour> eliminationDirecte(Tournoi tournoi, List<Participant> participants)
            throws MatchInvalideException {
        int n = participants.size();
        if ((n & (n - 1)) != 0) {
            throw new MatchInvalideException(
                    "L'élimination directe demande 2, 4, 8, 16... participants (actuellement " + n + ").");
        }

        List<Tour> tours = new ArrayList<>();
        int nombreMatchs = n / 2;
        for (int numero = 1; nombreMatchs >= 1; numero++, nombreMatchs /= 2) {
            List<Match> matchs = new ArrayList<>();
            for (int position = 1; position <= nombreMatchs; position++) {
                Participant premier = null;
                Participant second = null;
                if (numero == 1) {
                    premier = participants.get(2 * (position - 1));
                    second = participants.get(2 * position - 1);
                }
                matchs.add(nouveauMatch(tournoi, numero, position, premier, second));
            }
            tours.add(new Tour(numero, matchs));
        }
        return tours;
    }

    private List<Tour> championnat(Tournoi tournoi, List<Participant> participants) {
        // Méthode du cercle : on fixe le premier participant et on fait tourner les autres
        List<Participant> rotation = new ArrayList<>(participants);
        if (rotation.size() % 2 == 1) {
            rotation.add(null); // « repos » pour un nombre impair de participants
        }
        int n = rotation.size();

        List<Tour> tours = new ArrayList<>();
        for (int r = 0; r < n - 1; r++) {
            List<Match> matchs = new ArrayList<>();
            int position = 1;
            for (int i = 0; i < n / 2; i++) {
                Participant a = rotation.get(i);
                Participant b = rotation.get(n - 1 - i);
                if (a != null && b != null) {
                    matchs.add(nouveauMatch(tournoi, r + 1, position++, a, b));
                }
            }
            tours.add(new Tour(r + 1, matchs));

            Participant dernier = rotation.remove(n - 1);
            rotation.add(1, dernier);
        }
        return tours;
    }

    /** Date prévue : chaque tour est un jour, les matchs se suivent toutes les 2 heures à partir de 14h. */
    private Match nouveauMatch(Tournoi tournoi, int tour, int position, Participant premier, Participant second) {
        LocalDateTime dateHeure = tournoi.getDateDebut().atTime(14, 0)
                .plusDays(tour - 1L)
                .plusHours(2L * (position - 1));
        return new Match(null, tournoi, tour, position, premier, second, dateHeure, tournoi.getLieu());
    }
}
