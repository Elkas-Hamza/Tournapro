package com.tournapro.services;

import com.tournapro.depots.DepotMatch;
import com.tournapro.depots.DepotParticipant;
import com.tournapro.depots.DepotTournoi;
import com.tournapro.enumerations.StatutTournoi;
import com.tournapro.exceptions.BaseDeDonneesException;
import com.tournapro.exceptions.InscriptionException;
import com.tournapro.exceptions.MatchInvalideException;
import com.tournapro.exceptions.TournoiInvalideException;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Participant;
import com.tournapro.modeles.Tournoi;
import com.tournapro.utilitaires.Codes;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * Logique métier des tournois : création, modification, inscriptions et génération des matchs.
 * Les règles de cohérence sont dans le modèle ; ce service orchestre les dépôts.
 */
public class TournoiService {

    private final DepotTournoi depotTournoi = new DepotTournoi();
    private final DepotParticipant depotParticipant = new DepotParticipant();
    private final DepotMatch depotMatch = new DepotMatch();
    private final GenerateurTournoi generateur = new GenerateurTournoi();

    /** Tous les tournois, du plus récent au plus ancien (tri par date avec Comparator). */
    public List<Tournoi> lister() throws BaseDeDonneesException {
        return depotTournoi.trouverTous().stream()
                .sorted(Comparator.comparing(Tournoi::getDateDebut).reversed())
                .toList();
    }

    public Optional<Tournoi> trouver(Long id) throws BaseDeDonneesException {
        return depotTournoi.trouverParId(id);
    }

    public Tournoi creer(DonneesTournoi donnees) throws TournoiInvalideException, BaseDeDonneesException {
        List<String> codes = depotTournoi.trouverTous().stream().map(Tournoi::getCode).toList();
        int annee = donnees.dateDebut() == null ? LocalDate.now().getYear() : donnees.dateDebut().getYear();
        String code = String.format("TRN-%d-%02d", annee,
                Codes.prochainNumero("TRN-" + annee + "-", codes));

        Tournoi tournoi = new Tournoi(code, donnees.nom(), donnees.sport(), donnees.format(),
                donnees.typeParticipation(), donnees.dateDebut(), donnees.dateFin(), donnees.capaciteMax());
        appliquer(tournoi, donnees);
        depotTournoi.enregistrer(tournoi);
        return tournoi;
    }

    public void modifier(Long id, DonneesTournoi donnees) throws TournoiInvalideException, BaseDeDonneesException {
        depotTournoi.modifier(id, tournoi -> {
            boolean formatModifie = tournoi.getFormat() != donnees.format()
                    || tournoi.getSport() != donnees.sport()
                    || tournoi.getTypeParticipation() != donnees.typeParticipation();
            if (formatModifie && !tournoi.getMatchs().isEmpty()) {
                throw new TournoiInvalideException(
                        "Sport, format et type ne peuvent plus changer : les matchs sont déjà générés.");
            }
            if (donnees.capaciteMax() < tournoi.getNombreParticipants()) {
                throw new TournoiInvalideException("La capacité ne peut pas être inférieure aux "
                        + tournoi.getNombreParticipants() + " participants déjà inscrits.");
            }
            appliquer(tournoi, donnees);
        });
    }

    /** Suppression possible uniquement si le tournoi n'a pas commencé. */
    public void supprimer(Long id) throws TournoiInvalideException, BaseDeDonneesException {
        Tournoi tournoi = trouver(id).orElseThrow(() -> new TournoiInvalideException("Tournoi introuvable."));
        if (!tournoi.peutEtreSupprime()) {
            throw new TournoiInvalideException("Ce tournoi a déjà commencé : il ne peut pas être supprimé.");
        }
        depotTournoi.supprimer(id);
    }

    public void inscrire(Long tournoiId, Long participantId) throws InscriptionException, BaseDeDonneesException {
        Participant participant = trouverParticipant(participantId);
        depotTournoi.modifier(tournoiId, tournoi -> tournoi.ajouterParticipant(participant, LocalDate.now()));
    }

    public void desinscrire(Long tournoiId, Long participantId) throws InscriptionException, BaseDeDonneesException {
        Participant participant = trouverParticipant(participantId);
        depotTournoi.modifier(tournoiId, tournoi -> tournoi.retirerParticipant(participant));
    }

    /**
     * Crée tous les matchs du tournoi et le passe « En cours ».
     *
     * @throws MatchInvalideException si les matchs existent déjà ou si le nombre de participants ne convient pas
     */
    public void genererMatchs(Long tournoiId) throws MatchInvalideException, BaseDeDonneesException {
        List<String> codes = depotMatch.trouverTous().stream().map(Match::getCode).toList();
        int premierNumero = Codes.prochainNumero("M-", codes);

        depotTournoi.modifier(tournoiId, tournoi -> {
            if (tournoi.getStatut() == StatutTournoi.EN_COURS || tournoi.getStatut() == StatutTournoi.TERMINE) {
                throw new MatchInvalideException("Le tournoi a déjà commencé.");
            }
            for (Match match : generateur.genererMatchs(tournoi, premierNumero)) {
                tournoi.ajouterMatch(match);
            }
            tournoi.setStatut(StatutTournoi.EN_COURS);
        });
    }

    private Participant trouverParticipant(Long id) throws InscriptionException, BaseDeDonneesException {
        return depotParticipant.trouverParId(id)
                .orElseThrow(() -> new InscriptionException("Participant introuvable."));
    }

    private static void appliquer(Tournoi tournoi, DonneesTournoi donnees) throws TournoiInvalideException {
        tournoi.setNom(donnees.nom());
        tournoi.setDescription(donnees.description());
        tournoi.setSport(donnees.sport());
        tournoi.setFormat(donnees.format());
        tournoi.setTypeParticipation(donnees.typeParticipation());
        tournoi.setDateDebut(donnees.dateDebut());
        tournoi.setDateFin(donnees.dateFin());
        tournoi.setCapaciteMax(donnees.capaciteMax());
        tournoi.setLieu(donnees.lieu());
        tournoi.valider();
    }
}
