package com.tournapro.persistance;

import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.StatutMatch;
import com.tournapro.enumerations.StatutTournoi;
import com.tournapro.exceptions.BaseDeDonneesException;
import com.tournapro.modeles.MatchResume;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Statistiques du tableau de bord calculées directement en SQL (JDBC).
 * Les requêtes sont simples, ce qui permet de voir clairement PreparedStatement et ResultSet.
 * Ces méthodes ne contiennent aucune logique d'interface : elles renvoient des nombres ou des listes.
 */
public final class StatistiquesJdbc {

    /**
     * Sélection commune des matchs. Le nom d'un participant est celui d'un joueur
     * (prénom + nom, via la table joueurs) ou celui d'une équipe (nom seul).
     */
    private static final String SELECT_MATCHS = """
            SELECT m.code, t.nom AS tournoi, m.date_heure, m.terrain, m.statut, m.score1, m.score2,
                   CASE WHEN j1.id IS NULL THEN p1.nom ELSE CONCAT(j1.prenom, ' ', p1.nom) END AS nom1,
                   CASE WHEN j2.id IS NULL THEN p2.nom ELSE CONCAT(j2.prenom, ' ', p2.nom) END AS nom2
            FROM matchs m
            JOIN tournois t ON t.id = m.tournoi_id
            LEFT JOIN participants p1 ON p1.id = m.participant1_id
            LEFT JOIN joueurs j1 ON j1.id = m.participant1_id
            LEFT JOIN participants p2 ON p2.id = m.participant2_id
            LEFT JOIN joueurs j2 ON j2.id = m.participant2_id
            """;

    private StatistiquesJdbc() {
    }

    /** Nombre de tournois par discipline (les disciplines absentes valent 0). */
    public static Map<Sport, Long> compterTournoisParSport() throws BaseDeDonneesException {
        Map<Sport, Long> resultat = new EnumMap<>(Sport.class);
        for (Sport sport : Sport.values()) {
            resultat.put(sport, 0L);
        }
        String sql = "SELECT sport, COUNT(*) AS nombre FROM tournois GROUP BY sport";
        try (Connection connexion = ConnexionJdbc.ouvrir();
             PreparedStatement requete = connexion.prepareStatement(sql);
             ResultSet lignes = requete.executeQuery()) {
            while (lignes.next()) {
                resultat.put(Sport.valueOf(lignes.getString("sport")), lignes.getLong("nombre"));
            }
        } catch (SQLException e) {
            throw new BaseDeDonneesException("Lecture des tournois par discipline impossible.", e);
        }
        return resultat;
    }

    /** Matchs non encore validés à partir de {@code depuis}, du plus proche au plus lointain. */
    public static List<MatchResume> prochainsMatchs(LocalDateTime depuis, int limite) throws BaseDeDonneesException {
        String sql = SELECT_MATCHS + """
                WHERE m.statut <> ? AND m.date_heure >= ?
                ORDER BY m.date_heure
                LIMIT ?
                """;
        try (Connection connexion = ConnexionJdbc.ouvrir();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, StatutMatch.VALIDE.name());
            requete.setTimestamp(2, Timestamp.valueOf(depuis));
            requete.setInt(3, limite);
            return lireMatchs(requete);
        } catch (SQLException e) {
            throw new BaseDeDonneesException("Lecture des prochains matchs impossible.", e);
        }
    }

    /** Derniers matchs validés, du plus récent au plus ancien. */
    public static List<MatchResume> derniersMatchsValides(int limite) throws BaseDeDonneesException {
        String sql = SELECT_MATCHS + """
                WHERE m.statut = ?
                ORDER BY m.date_heure DESC
                LIMIT ?
                """;
        try (Connection connexion = ConnexionJdbc.ouvrir();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, StatutMatch.VALIDE.name());
            requete.setInt(2, limite);
            return lireMatchs(requete);
        } catch (SQLException e) {
            throw new BaseDeDonneesException("Lecture des derniers matchs impossible.", e);
        }
    }

    private static List<MatchResume> lireMatchs(PreparedStatement requete) throws SQLException {
        List<MatchResume> matchs = new ArrayList<>();
        try (ResultSet lignes = requete.executeQuery()) {
            while (lignes.next()) {
                Timestamp date = lignes.getTimestamp("date_heure");
                matchs.add(new MatchResume(
                        lignes.getString("code"),
                        lignes.getString("tournoi"),
                        lignes.getString("nom1"),
                        lignes.getString("nom2"),
                        date == null ? null : date.toLocalDateTime(),
                        lignes.getString("terrain"),
                        StatutMatch.valueOf(lignes.getString("statut")),
                        lignes.getInt("score1"),
                        lignes.getInt("score2")));
            }
        }
        return matchs;
    }

    /** Nombre de tournois par statut (les statuts absents valent 0). */
    public static Map<StatutTournoi, Long> compterTournoisParStatut() throws BaseDeDonneesException {
        Map<StatutTournoi, Long> resultat = new EnumMap<>(StatutTournoi.class);
        for (StatutTournoi statut : StatutTournoi.values()) {
            resultat.put(statut, 0L);
        }
        String sql = "SELECT statut, COUNT(*) AS nombre FROM tournois GROUP BY statut";
        try (Connection connexion = ConnexionJdbc.ouvrir();
             PreparedStatement requete = connexion.prepareStatement(sql);
             ResultSet lignes = requete.executeQuery()) {
            while (lignes.next()) {
                resultat.put(StatutTournoi.valueOf(lignes.getString("statut")), lignes.getLong("nombre"));
            }
        } catch (SQLException e) {
            throw new BaseDeDonneesException("Lecture des statistiques de tournois impossible.", e);
        }
        return resultat;
    }

    /** Nombre de matchs par statut. */
    public static Map<StatutMatch, Long> compterMatchsParStatut() throws BaseDeDonneesException {
        Map<StatutMatch, Long> resultat = new EnumMap<>(StatutMatch.class);
        for (StatutMatch statut : StatutMatch.values()) {
            resultat.put(statut, 0L);
        }
        String sql = "SELECT statut, COUNT(*) AS nombre FROM matchs GROUP BY statut";
        try (Connection connexion = ConnexionJdbc.ouvrir();
             PreparedStatement requete = connexion.prepareStatement(sql);
             ResultSet lignes = requete.executeQuery()) {
            while (lignes.next()) {
                resultat.put(StatutMatch.valueOf(lignes.getString("statut")), lignes.getLong("nombre"));
            }
        } catch (SQLException e) {
            throw new BaseDeDonneesException("Lecture des statistiques de matchs impossible.", e);
        }
        return resultat;
    }

    /** Nombre de matchs non validés dont la date est postérieure à {@code depuis} (« matchs à venir »). */
    public static long compterMatchsAVenir(LocalDateTime depuis) throws BaseDeDonneesException {
        String sql = "SELECT COUNT(*) FROM matchs WHERE statut <> ? AND date_heure >= ?";
        try (Connection connexion = ConnexionJdbc.ouvrir();
             PreparedStatement requete = connexion.prepareStatement(sql)) {
            requete.setString(1, StatutMatch.VALIDE.name());
            requete.setTimestamp(2, java.sql.Timestamp.valueOf(depuis));
            try (ResultSet ligne = requete.executeQuery()) {
                return ligne.next() ? ligne.getLong(1) : 0L;
            }
        } catch (SQLException e) {
            throw new BaseDeDonneesException("Lecture des matchs à venir impossible.", e);
        }
    }

    /** Nombre de joueurs enregistrés. */
    public static long compterJoueurs() throws BaseDeDonneesException {
        return compterTable("SELECT COUNT(*) FROM joueurs");
    }

    /** Nombre d'équipes enregistrées. */
    public static long compterEquipes() throws BaseDeDonneesException {
        return compterTable("SELECT COUNT(*) FROM equipes");
    }

    private static long compterTable(String sql) throws BaseDeDonneesException {
        try (Connection connexion = ConnexionJdbc.ouvrir();
             PreparedStatement requete = connexion.prepareStatement(sql);
             ResultSet ligne = requete.executeQuery()) {
            return ligne.next() ? ligne.getLong(1) : 0L;
        } catch (SQLException e) {
            throw new BaseDeDonneesException("Lecture du compteur impossible : " + sql, e);
        }
    }
}
