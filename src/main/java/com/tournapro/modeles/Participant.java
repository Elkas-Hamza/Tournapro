package com.tournapro.modeles;

import com.tournapro.enumerations.Sport;
import com.tournapro.enumerations.TypeParticipation;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Classe abstraite : tout ce qui peut s'inscrire à un tournoi (un joueur ou une équipe).
 *
 * <p>Concepts illustrés :
 * <ul>
 *   <li><b>Abstraction</b> : la classe ne peut pas être instanciée directement ;</li>
 *   <li><b>Héritage</b> : {@link Joueur} et {@link Equipe} héritent des attributs communs ;</li>
 *   <li><b>Polymorphisme</b> : {@link #getNomAffichage()} n'a pas le même comportement selon la sous-classe ;</li>
 *   <li><b>Comparable</b> : les participants sont triés par nom d'affichage.</li>
 * </ul>
 *
 * <p>Persistance : héritage JOINED (une table {@code participants} commune,
 * puis {@code joueurs} et {@code equipes} pour les données propres à chaque sous-classe).
 */
@Entity
@Table(name = "participants")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Participant implements Comparable<Participant> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 30)
    private String code;

    @Column(nullable = false, length = 100)
    private String nom;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private Sport sport;

    @Column(name = "date_inscription", nullable = false)
    private LocalDate dateInscription;

    protected Participant() {
    }

    protected Participant(String code, String nom, Sport sport, LocalDate dateInscription) {
        this.code = code;
        this.nom = nom;
        this.sport = sport;
        this.dateInscription = dateInscription;
    }

    /** Nom tel qu'il est affiché dans l'interface (implémenté par chaque sous-classe). */
    public abstract String getNomAffichage();

    /** Indique si ce participant est un joueur seul ou une équipe. */
    public abstract TypeParticipation getTypeParticipation();

    @Override
    public int compareTo(Participant autre) {
        return getNomAffichage().compareToIgnoreCase(autre.getNomAffichage());
    }

    /** Deux participants sont égaux s'ils ont le même identifiant de base de données. */
    @Override
    public boolean equals(Object objet) {
        if (this == objet) {
            return true;
        }
        if (!(objet instanceof Participant autre)) {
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
        return getNomAffichage();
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

    public Sport getSport() {
        return sport;
    }

    public void setSport(Sport sport) {
        this.sport = sport;
    }

    public LocalDate getDateInscription() {
        return dateInscription;
    }

    public void setDateInscription(LocalDate dateInscription) {
        this.dateInscription = dateInscription;
    }
}
