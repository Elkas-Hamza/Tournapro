package com.tournapro.services;

import com.tournapro.depots.DepotMatch;
import com.tournapro.depots.DepotParticipant;
import com.tournapro.enumerations.StatutMatch;
import com.tournapro.enumerations.TypeParticipation;
import com.tournapro.exceptions.BaseDeDonneesException;
import com.tournapro.exceptions.ParticipantInvalideException;
import com.tournapro.modeles.Equipe;
import com.tournapro.modeles.Joueur;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Participant;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Logique métier des joueurs et des équipes : création, modification, effectif.
 */
public class ParticipantService {

    private final DepotParticipant depot = new DepotParticipant();

    /** Joueurs triés par nom (Comparable). */
    public List<Joueur> listerJoueurs() throws BaseDeDonneesException {
        return depot.trouverTous().stream()
                .filter(Joueur.class::isInstance)
                .map(Joueur.class::cast)
                .sorted()
                .toList();
    }

    public List<Equipe> listerEquipes() throws BaseDeDonneesException {
        return depot.trouverTous().stream()
                .filter(Equipe.class::isInstance)
                .map(Equipe.class::cast)
                .sorted()
                .toList();
    }

    public Optional<Participant> trouver(Long id) throws BaseDeDonneesException {
        return depot.trouverParId(id);
    }

    /** Participants pouvant s'inscrire à un tournoi de ce type (joueurs ou équipes). */
    public List<Participant> listerParType(TypeParticipation type) throws BaseDeDonneesException {
        return depot.trouverTous().stream()
                .filter(p -> p.getTypeParticipation() == type)
                .sorted()
                .toList();
    }

    public Joueur creerJoueur(DonneesJoueur donnees) throws ParticipantInvalideException, BaseDeDonneesException {
        verifierCodeLibre(donnees.licence(), null);
        Joueur joueur = new Joueur(donnees.licence(), donnees.nom(), donnees.prenom(),
                donnees.sport(), LocalDate.now());
        appliquer(joueur, donnees);
        depot.enregistrer(joueur);
        return joueur;
    }

    public void modifierJoueur(Long id, DonneesJoueur donnees) throws ParticipantInvalideException, BaseDeDonneesException {
        verifierCodeLibre(donnees.licence(), id);
        depot.modifier(id, participant -> {
            if (!(participant instanceof Joueur joueur)) {
                throw new ParticipantInvalideException("Ce participant n'est pas un joueur.");
            }
            appliquer(joueur, donnees);
        });
    }

    public Equipe creerEquipe(DonneesEquipe donnees) throws ParticipantInvalideException, BaseDeDonneesException {
        verifierCodeLibre(donnees.code(), null);
        Equipe equipe = new Equipe(donnees.code(), donnees.nom(), donnees.sport(), LocalDate.now());
        equipe.setClub(donnees.club());
        depot.enregistrer(equipe);
        return equipe;
    }

    public void modifierEquipe(Long id, DonneesEquipe donnees) throws ParticipantInvalideException, BaseDeDonneesException {
        verifierCodeLibre(donnees.code(), id);
        depot.modifier(id, participant -> {
            if (!(participant instanceof Equipe equipe)) {
                throw new ParticipantInvalideException("Ce participant n'est pas une équipe.");
            }
            if (donnees.nom() == null || donnees.nom().isBlank()) {
                throw new ParticipantInvalideException("Le nom de l'équipe est obligatoire.");
            }
            equipe.setCode(donnees.code());
            equipe.setNom(donnees.nom().trim());
            equipe.setSport(donnees.sport());
            equipe.setClub(donnees.club());
        });
    }

    /** Ajoute un joueur à l'effectif d'une équipe (règles de sport et de doublon dans le modèle). */
    public void ajouterMembre(Long equipeId, Long joueurId) throws ParticipantInvalideException, BaseDeDonneesException {
        Joueur joueur = trouverJoueur(joueurId);
        depot.modifier(equipeId, participant -> {
            if (!(participant instanceof Equipe equipe)) {
                throw new ParticipantInvalideException("Ce participant n'est pas une équipe.");
            }
            equipe.ajouterMembre(joueur);
        });
    }

    public void retirerMembre(Long equipeId, Long joueurId) throws ParticipantInvalideException, BaseDeDonneesException {
        Joueur joueur = trouverJoueur(joueurId);
        depot.modifier(equipeId, participant -> {
            if (participant instanceof Equipe equipe) {
                equipe.retirerMembre(joueur);
            }
        });
    }

    public void definirCapitaine(Long equipeId, Long joueurId) throws ParticipantInvalideException, BaseDeDonneesException {
        Joueur joueur = trouverJoueur(joueurId);
        depot.modifier(equipeId, participant -> {
            if (participant instanceof Equipe equipe) {
                equipe.definirCapitaine(joueur);
            }
        });
    }

    /** Supprime un joueur ou une équipe (inscriptions et effectifs liés sont supprimés en cascade). */
    public void supprimer(Long id) throws BaseDeDonneesException {
        depot.supprimer(id);
    }

    /** Bilan des matchs validés du participant. */
    public StatistiquesParticipant statistiques(Participant participant) throws BaseDeDonneesException {
        List<Match> matchsDuParticipant = new DepotMatch().trouverTous().stream()
                .filter(m -> m.getStatut() == StatutMatch.VALIDE
                        && (participant.equals(m.getParticipant1()) || participant.equals(m.getParticipant2())))
                .toList();
        int victoires = 0;
        int nuls = 0;
        int defaites = 0;
        for (Match match : matchsDuParticipant) {
            if (match.estNul()) {
                nuls++;
            } else if (participant.equals(match.getVainqueur())) {
                victoires++;
            } else {
                defaites++;
            }
        }
        return new StatistiquesParticipant(matchsDuParticipant.size(), victoires, nuls, defaites);
    }

    private Joueur trouverJoueur(Long id) throws ParticipantInvalideException, BaseDeDonneesException {
        return depot.trouverParId(id)
                .filter(Joueur.class::isInstance)
                .map(Joueur.class::cast)
                .orElseThrow(() -> new ParticipantInvalideException("Joueur introuvable."));
    }

    /** Refuse un code déjà utilisé par un autre participant. */
    private void verifierCodeLibre(String code, Long idActuel) throws ParticipantInvalideException, BaseDeDonneesException {
        if (code == null || code.isBlank()) {
            throw new ParticipantInvalideException("Le code est obligatoire.");
        }
        boolean pris = depot.trouverTous().stream()
                .anyMatch(p -> p.getCode().equalsIgnoreCase(code.trim()) && !p.getId().equals(idActuel));
        if (pris) {
            throw new ParticipantInvalideException("Ce code est déjà utilisé : " + code.trim());
        }
    }

    private static void appliquer(Joueur joueur, DonneesJoueur donnees) throws ParticipantInvalideException {
        if (donnees.prenom() == null || donnees.prenom().isBlank()) {
            throw new ParticipantInvalideException("Le prénom est obligatoire.");
        }
        joueur.setCode(donnees.licence().trim());
        joueur.setNom(donnees.nom().trim());
        joueur.setPrenom(donnees.prenom().trim());
        joueur.setSport(donnees.sport());
        joueur.setCourriel(donnees.courriel());
        joueur.setTelephone(donnees.telephone());
        joueur.setClub(donnees.club());
        joueur.setDateNaissance(donnees.dateNaissance());
    }
}
