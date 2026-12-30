package com.tournapro.modeles;

import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.TypeParticipation;
import com.tournapro.exceptions.ParticipantInvalideException;
import jakarta.persistence.*;

import java.time.LocalDate;

/**
 * Joueur individuel (licencié). Hérite de {@link Participant}.
 * Le champ {@code code} de la classe mère contient le numéro de licence (ex. LIC-88412).
 */
@Entity
@Table(name = "joueurs")
@PrimaryKeyJoinColumn(name = "id")
public class Joueur extends Participant {

    @Column(nullable = false, length = 100)
    private String prenom;

    @Column(length = 150)
    private String courriel;

    @Column(length = 30)
    private String telephone;

    @Column(length = 150)
    private String club;

    @Column(name = "date_naissance")
    private LocalDate dateNaissance;

    public Joueur() {
        super();
    }

    /**
     * Crée un joueur après vérification des champs obligatoires.
     *
     * @throws ParticipantInvalideException si le nom, le prénom, la licence ou le sport sont absents
     */
    public Joueur(String licence, String nom, String prenom, Sport sport,
                  LocalDate dateInscription) throws ParticipantInvalideException {
        super(licence, nom, sport, dateInscription);
        if (licence == null || licence.isBlank()) {
            throw new ParticipantInvalideException("Le numéro de licence est obligatoire.");
        }
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new ParticipantInvalideException("Le nom et le prénom sont obligatoires.");
        }
        if (sport == null) {
            throw new ParticipantInvalideException("Le sport est obligatoire.");
        }
        this.prenom = prenom.trim();
    }

    @Override
    public String getNomAffichage() {
        return (getPrenom() == null ? "" : getPrenom() + " ") + getNom();
    }

    @Override
    public TypeParticipation getTypeParticipation() {
        return TypeParticipation.INDIVIDUEL;
    }

    public String getLicence() {
        return getCode();
    }

    public String getPrenom() {
        return prenom;
    }

    public void setPrenom(String prenom) {
        this.prenom = prenom;
    }

    public String getCourriel() {
        return courriel;
    }

    public void setCourriel(String courriel) {
        this.courriel = courriel;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public String getClub() {
        return club;
    }

    public void setClub(String club) {
        this.club = club;
    }

    public LocalDate getDateNaissance() {
        return dateNaissance;
    }

    public void setDateNaissance(LocalDate dateNaissance) {
        this.dateNaissance = dateNaissance;
    }
}
