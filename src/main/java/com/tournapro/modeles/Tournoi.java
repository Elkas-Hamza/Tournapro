package com.tournapro.modeles;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.StatutTournoi;
import com.tournapro.enumerations.TypeParticipation;
import com.tournapro.exceptions.InscriptionException;
import com.tournapro.exceptions.MatchInvalideException;
import com.tournapro.exceptions.TournoiInvalideException;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Une compétition : règles, dates, inscriptions et matchs.
 *
 * <p>Relations : {@code @OneToMany} vers les inscriptions et les matchs.
 * Supprimer un tournoi supprime ses inscriptions et ses matchs (cascade).
 */
@Entity
@Table(name = "tournois")
public class Tournoi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 20)
    private String code;

    @Column(nullable = false, length = 150)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Sport sport;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private FormatTournoi format;

    @Enumerated(EnumType.STRING)
    @Column(name = "type_participation", nullable = false, length = 20)
    private TypeParticipation typeParticipation;

    @Column(name = "date_debut", nullable = false)
    private LocalDate dateDebut;

    @Column(name = "date_fin", nullable = false)
    private LocalDate dateFin;

    @Column(name = "capacite_max", nullable = false)
    private int capaciteMax;

    @Column(length = 150)
    private String lieu;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StatutTournoi statut = StatutTournoi.PLANIFIE;

    @OneToMany(mappedBy = "tournoi", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Inscription> inscriptions = new ArrayList<>();

    @OneToMany(mappedBy = "tournoi", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("tour ASC, position ASC")
    private List<Match> matchs = new ArrayList<>();

    public Tournoi() {
    }

    /**
     * Crée un tournoi après vérification des règles de cohérence.
     *
     * @throws TournoiInvalideException si une donnée obligatoire manque ou si les dates sont incohérentes
     */
    public Tournoi(String code, String nom, Sport sport, FormatTournoi format,
                   TypeParticipation typeParticipation, LocalDate dateDebut, LocalDate dateFin,
                   int capaciteMax) throws TournoiInvalideException {
        this.code = code;
        this.nom = nom;
        this.sport = sport;
        this.format = format;
        this.typeParticipation = typeParticipation;
        this.dateDebut = dateDebut;
        this.dateFin = dateFin;
        this.capaciteMax = capaciteMax;
        valider();
    }

    /**
     * Vérifie que le tournoi est cohérent.
     *
     * @throws TournoiInvalideException avec un message lisible par l'utilisateur
     */
    public void valider() throws TournoiInvalideException {
        if (nom == null || nom.isBlank()) {
            throw new TournoiInvalideException("Le nom du tournoi est obligatoire.");
        }
        if (sport == null || format == null || typeParticipation == null) {
            throw new TournoiInvalideException("Le sport, le format et le type de participation sont obligatoires.");
        }
        if (dateDebut == null || dateFin == null) {
            throw new TournoiInvalideException("Les dates de début et de clôture sont obligatoires.");
        }
        if (!dateFin.isAfter(dateDebut)) {
            throw new TournoiInvalideException(
                    "La date de clôture doit être postérieure à la date de début.");
        }
        if (capaciteMax < 2) {
            throw new TournoiInvalideException("Un tournoi doit accepter au moins 2 participants.");
        }
    }

    /**
     * Inscrit un participant au tournoi.
     *
     * @throws InscriptionException si le tournoi est commencé, complet, si le participant est
     *                              déjà inscrit, ou s'il ne correspond pas au type ou au sport du tournoi
     */
    public Inscription ajouterParticipant(Participant participant, LocalDate dateInscription)
            throws InscriptionException {
        if (participant == null) {
            throw new InscriptionException("Aucun participant sélectionné.");
        }
        if (!statut.permetSuppression()) {
            throw new InscriptionException("Les inscriptions sont closes : le tournoi a déjà commencé.");
        }
        if (participant.getTypeParticipation() != typeParticipation) {
            throw new InscriptionException(
                    "Ce tournoi accepte uniquement des participants de type " + typeParticipation.getLibelle() + ".");
        }
        if (participant.getSport() != sport) {
            throw new InscriptionException("Le participant ne pratique pas le sport du tournoi.");
        }
        if (getParticipants().contains(participant)) {
            throw new InscriptionException(participant.getNomAffichage() + " est déjà inscrit.");
        }
        if (inscriptions.size() >= capaciteMax) {
            throw new InscriptionException("Le tournoi est complet (" + capaciteMax + " places).");
        }
        Inscription inscription = new Inscription(this, participant, dateInscription);
        inscriptions.add(inscription);
        return inscription;
    }

    /**
     * Retire un participant. Impossible une fois le tournoi commencé.
     *
     * @throws InscriptionException si le tournoi a commencé ou si le participant n'est pas inscrit
     */
    public void retirerParticipant(Participant participant) throws InscriptionException {
        if (!statut.permetSuppression()) {
            throw new InscriptionException("Impossible de désinscrire un participant : le tournoi a commencé.");
        }
        boolean retire = inscriptions.removeIf(i -> i.getParticipant().equals(participant));
        if (!retire) {
            throw new InscriptionException("Ce participant n'est pas inscrit à ce tournoi.");
        }
    }

    /**
     * Ajoute un match, à condition que ses participants soient inscrits au tournoi.
     *
     * @throws MatchInvalideException si un participant n'est pas inscrit
     */
    public void ajouterMatch(Match match) throws MatchInvalideException {
        if (match == null) {
            throw new MatchInvalideException("Le match est vide.");
        }
        List<Participant> inscrits = getParticipants();
        if (match.getParticipant1() != null && !inscrits.contains(match.getParticipant1())
                || match.getParticipant2() != null && !inscrits.contains(match.getParticipant2())) {
            throw new MatchInvalideException("Les deux participants doivent être inscrits au tournoi.");
        }
        match.setTournoi(this);
        matchs.add(match);
    }

    /** Peut-on supprimer ce tournoi ? Seulement s'il n'a pas commencé. */
    public boolean peutEtreSupprime() {
        return statut.permetSuppression();
    }

    /** Liste des participants inscrits, en lecture seule. */
    public List<Participant> getParticipants() {
        return inscriptions.stream()
                .map(Inscription::getParticipant)
                .toList();
    }

    public int getNombreParticipants() {
        return inscriptions.size();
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

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Sport getSport() {
        return sport;
    }

    public void setSport(Sport sport) {
        this.sport = sport;
    }

    public FormatTournoi getFormat() {
        return format;
    }

    public void setFormat(FormatTournoi format) {
        this.format = format;
    }

    public TypeParticipation getTypeParticipation() {
        return typeParticipation;
    }

    public void setTypeParticipation(TypeParticipation typeParticipation) {
        this.typeParticipation = typeParticipation;
    }

    public LocalDate getDateDebut() {
        return dateDebut;
    }

    public void setDateDebut(LocalDate dateDebut) {
        this.dateDebut = dateDebut;
    }

    public LocalDate getDateFin() {
        return dateFin;
    }

    public void setDateFin(LocalDate dateFin) {
        this.dateFin = dateFin;
    }

    public int getCapaciteMax() {
        return capaciteMax;
    }

    public void setCapaciteMax(int capaciteMax) {
        this.capaciteMax = capaciteMax;
    }

    public String getLieu() {
        return lieu;
    }

    public void setLieu(String lieu) {
        this.lieu = lieu;
    }

    public StatutTournoi getStatut() {
        return statut;
    }

    public void setStatut(StatutTournoi statut) {
        this.statut = statut;
    }

    /** Inscriptions en lecture seule : on passe par {@link #ajouterParticipant} pour les modifier. */
    public List<Inscription> getInscriptions() {
        return Collections.unmodifiableList(inscriptions);
    }

    /** Matchs en lecture seule : on passe par {@link #ajouterMatch} pour les modifier. */
    public List<Match> getMatchs() {
        return Collections.unmodifiableList(matchs);
    }

    @Override
    public String toString() {
        return nom;
    }
}
