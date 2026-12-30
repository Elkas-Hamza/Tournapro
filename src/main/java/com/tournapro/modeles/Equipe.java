package com.tournapro.modeles;

import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.TypeParticipation;
import com.tournapro.exceptions.ParticipantInvalideException;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Équipe composée de joueurs, avec un capitaine. Hérite de {@link Participant}.
 * Le champ {@code code} de la classe mère contient le code d'équipe (ex. EQ-101).
 *
 * <p>Relations : {@code @ManyToOne} vers le capitaine, {@code @ManyToMany} vers l'effectif
 * (table de jonction {@code membres_equipe}).
 */
@Entity
@Table(name = "equipes")
@PrimaryKeyJoinColumn(name = "id")
public class Equipe extends Participant {

    @Column(length = 150)
    private String club;

    @ManyToOne
    @JoinColumn(name = "capitaine_id")
    private Joueur capitaine;

    @ManyToMany
    @JoinTable(name = "membres_equipe",
            joinColumns = @JoinColumn(name = "equipe_id"),
            inverseJoinColumns = @JoinColumn(name = "joueur_id"))
    private List<Joueur> membres = new ArrayList<>();

    public Equipe() {
        super();
    }

    /**
     * @throws ParticipantInvalideException si le nom, le code ou le sport sont absents
     */
    public Equipe(String code, String nom, Sport sport, LocalDate dateInscription)
            throws ParticipantInvalideException {
        super(code, nom, sport, dateInscription);
        if (code == null || code.isBlank()) {
            throw new ParticipantInvalideException("Le code de l'équipe est obligatoire.");
        }
        if (nom == null || nom.isBlank()) {
            throw new ParticipantInvalideException("Le nom de l'équipe est obligatoire.");
        }
        if (sport == null) {
            throw new ParticipantInvalideException("Le sport est obligatoire.");
        }
    }

    @Override
    public String getNomAffichage() {
        return getNom();
    }

    @Override
    public TypeParticipation getTypeParticipation() {
        return TypeParticipation.EQUIPE;
    }

    /**
     * Ajoute un joueur à l'effectif. Le joueur doit pratiquer le même sport que l'équipe
     * et ne pas déjà être membre.
     */
    public void ajouterMembre(Joueur joueur) throws ParticipantInvalideException {
        if (joueur == null) {
            throw new ParticipantInvalideException("Aucun joueur sélectionné.");
        }
        if (joueur.getSport() != getSport()) {
            throw new ParticipantInvalideException(
                    joueur.getNomAffichage() + " ne pratique pas le sport de l'équipe.");
        }
        if (membres.contains(joueur)) {
            throw new ParticipantInvalideException(
                    joueur.getNomAffichage() + " fait déjà partie de l'équipe.");
        }
        membres.add(joueur);
        if (capitaine == null) {
            capitaine = joueur;
        }
    }

    /**
     * Retire un joueur de l'effectif. Le capitaine ne peut pas être retiré :
     * il faut d'abord désigner un autre capitaine.
     */
    public void retirerMembre(Joueur joueur) throws ParticipantInvalideException {
        if (!membres.contains(joueur)) {
            throw new ParticipantInvalideException("Ce joueur ne fait pas partie de l'équipe.");
        }
        if (joueur.equals(capitaine)) {
            throw new ParticipantInvalideException(
                    "Désignez d'abord un nouveau capitaine avant de retirer celui-ci.");
        }
        membres.remove(joueur);
    }

    /** Désigne le capitaine, qui doit déjà faire partie de l'effectif. */
    public void definirCapitaine(Joueur joueur) throws ParticipantInvalideException {
        if (!membres.contains(joueur)) {
            throw new ParticipantInvalideException("Le capitaine doit être membre de l'équipe.");
        }
        this.capitaine = joueur;
    }

    public int getNombreMembres() {
        return membres.size();
    }

    public Joueur getCapitaine() {
        return capitaine;
    }

    /** Liste en lecture seule : seule la classe peut modifier l'effectif. */
    public List<Joueur> getMembres() {
        return Collections.unmodifiableList(membres);
    }

    public String getClub() {
        return club;
    }

    public void setClub(String club) {
        this.club = club;
    }
}
