package com.tournapro.modeles;

import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Lien entre un tournoi et un participant inscrit (table "inscriptions" en base).
 * Permet de conserver la date d'inscription pour chaque participant.
 */
@Entity
@Table(name = "inscriptions", uniqueConstraints =
        @UniqueConstraint(columnNames = {"tournoi_id", "participant_id"}))
public class Inscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tournoi_id", nullable = false)
    private Tournoi tournoi;

    @ManyToOne(optional = false)
    @JoinColumn(name = "participant_id", nullable = false)
    private Participant participant;

    @Column(name = "date_inscription", nullable = false)
    private LocalDate dateInscription;

    public Inscription() {
    }

    public Inscription(Tournoi tournoi, Participant participant, LocalDate dateInscription) {
        this.tournoi = tournoi;
        this.participant = participant;
        this.dateInscription = dateInscription;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Tournoi getTournoi() {
        return tournoi;
    }

    public void setTournoi(Tournoi tournoi) {
        this.tournoi = tournoi;
    }

    public Participant getParticipant() {
        return participant;
    }

    public void setParticipant(Participant participant) {
        this.participant = participant;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }
}
