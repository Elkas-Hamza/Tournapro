package com.tournapro.modeles;

import com.tournapro.enumerations.StatutMatch;
import com.tournapro.exceptions.MatchInvalideException;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Une rencontre entre deux participants d'un tournoi.
 *
 * <p>Cycle de vie : {@code PROGRAMME} -> {@code A_VALIDER} (score saisi)
 * -> {@code VALIDE} (résultat officiel, le classement peut alors être recalculé).
 */
@Entity
@Table(name = "matchs")
public class Match {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tournoi_id", nullable = false)
    private Tournoi tournoi;

    /** Numéro de la phase (1 = premier tour, 2 = tour suivant, etc.). */
    @Column(nullable = false)
    private int tour;

    @Column(nullable = false)
    private int position;

    @ManyToOne
    @JoinColumn(name = "participant1_id")
    private Participant participant1;

    @ManyToOne
    @JoinColumn(name = "participant2_id")
    private Participant participant2;

    @Column(nullable = false)
    private int score1;

    @Column(nullable = false)
    private int score2;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutMatch statut = StatutMatch.PROGRAMME;

    @Column(name = "date_heure")
    private LocalDateTime dateHeure;

    @Column(length = 100)
    private String terrain;

    public Match() {
    }

    public Match(String code, Tournoi tournoi, int tour, int position,
                 Participant participant1, Participant participant2,
                 LocalDateTime dateHeure, String terrain) {
        this.code = code;
        this.tournoi = tournoi;
        this.tour = tour;
        this.position = position;
        this.participant1 = participant1;
        this.participant2 = participant2;
        this.dateHeure = dateHeure;
        this.terrain = terrain;
    }

    /** Un match peut recevoir un score seulement si ses deux participants sont connus. */
    public boolean estPret() {
        return participant1 != null && participant2 != null && statut == StatutMatch.PROGRAMME;
    }

    /**
     * Enregistre un score en attente de validation.
     *
     * @throws MatchInvalideException si le match n'est pas prêt, déjà validé, ou si un score est hors limites
     */
    public void saisirScore(int score1, int score2) throws MatchInvalideException {
        if (statut == StatutMatch.VALIDE) {
            throw new MatchInvalideException("Ce match est déjà validé : utilisez la correction.");
        }
        if (participant1 == null || participant2 == null) {
            throw new MatchInvalideException("Les deux participants ne sont pas encore connus.");
        }
        verifierScore(score1);
        verifierScore(score2);
        this.score1 = score1;
        this.score2 = score2;
        this.statut = StatutMatch.A_VALIDER;
    }

    /**
     * Valide le score saisi : il devient le résultat officiel.
     *
     * @throws MatchInvalideException si aucun score n'a été saisi
     */
    public void validerResultat() throws MatchInvalideException {
        if (statut != StatutMatch.A_VALIDER) {
            throw new MatchInvalideException("Seul un score saisi (à valider) peut être validé.");
        }
        this.statut = StatutMatch.VALIDE;
    }

    /** Le vainqueur, ou {@code null} si le match n'est pas validé ou s'il est nul. */
    public Participant getVainqueur() {
        if (statut != StatutMatch.VALIDE || score1 == score2) {
            return null;
        }
        return score1 > score2 ? participant1 : participant2;
    }

    /** Le perdant, ou {@code null} si le match n'est pas validé ou s'il est nul. */
    public Participant getPerdant() {
        Participant vainqueur = getVainqueur();
        if (vainqueur == null) {
            return null;
        }
        return vainqueur == participant1 ? participant2 : participant1;
    }

    public boolean estNul() {
        return statut == StatutMatch.VALIDE && score1 == score2;
    }

    /** Texte du score tel qu'affiché dans l'interface, ex. « 4 - 2 », ou « - » si pas encore saisi. */
    public String getScoreAffichage() {
        return statut == StatutMatch.PROGRAMME ? "-" : score1 + " - " + score2;
    }

    public String getNomParticipant1() {
        return participant1 == null ? "En attente" : participant1.getNomAffichage();
    }

    public String getNomParticipant2() {
        return participant2 == null ? "En attente" : participant2.getNomAffichage();
    }

    private static void verifierScore(int score) throws MatchInvalideException {
        if (score < 0 || score > 999) {
            throw new MatchInvalideException("Le score doit être compris entre 0 et 999.");
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }

    public Tournoi getTournoi() {
        return tournoi;
    }

    public void setTournoi(Tournoi tournoi) {
        this.tournoi = tournoi;
    }

    public int getTour() {
        return tour;
    }

    public void setTour(int tour) {
        this.tour = tour;
    }

    public int getPosition() {
        return position;
    }

    public void setPosition(int position) {
        this.position = position;
    }

    public Participant getParticipant1() {
        return participant1;
    }

    public void setParticipant1(Participant participant1) {
        this.participant1 = participant1;
    }

    public Participant getParticipant2() {
        return participant2;
    }

    public void setParticipant2(Participant participant2) {
        this.participant2 = participant2;
    }

    public int getScore1() {
        return score1;
    }

    public void setScore1(int score1) {
        this.score1 = score1;
    }

    public int getScore2() {
        return score2;
    }

    public void setScore2(int score2) {
        this.score2 = score2;
    }

    public StatutMatch getStatut() {
        return statut;
    }

    public void setStatut(StatutMatch statut) {
        this.statut = statut;
    }

    public LocalDateTime getDateHeure() {
        return dateHeure;
    }

    public void setDateHeure(LocalDateTime dateHeure) {
        this.dateHeure = dateHeure;
    }

    public String getTerrain() {
        return terrain;
    }

    public void setTerrain(String terrain) {
        this.terrain = terrain;
    }

    @Override
    public boolean equals(Object objet) {
        if (this == objet) {
            return true;
        }
        if (!(objet instanceof Match autre)) {
            return false;
        }
        return id != null && Objects.equals(id, autre.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }

    @Override
    public String toString() {
        return getNomParticipant1() + " " + getScoreAffichage() + " " + getNomParticipant2();
    }
}
