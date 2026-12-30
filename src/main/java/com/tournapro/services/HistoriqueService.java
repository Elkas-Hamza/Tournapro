package com.tournapro.services;

import com.tournapro.depots.DepotTournoi;
import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.StatutTournoi;
import com.tournapro.exceptions.BaseDeDonneesException;
import com.tournapro.modeles.Classement;
import com.tournapro.modeles.LigneClassement;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Participant;
import com.tournapro.modeles.Tournoi;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/** Palmarès des tournois terminés, du plus récent au plus ancien. */
public class HistoriqueService {

    private final DepotTournoi depotTournoi = new DepotTournoi();

    public List<LigneHistorique> lister() throws BaseDeDonneesException {
        return depotTournoi.trouverTous().stream()
                .filter(t -> t.getStatut() == StatutTournoi.TERMINE)
                .sorted(Comparator.comparing(Tournoi::getDateFin).reversed())
                .map(HistoriqueService::resumer)
                .toList();
    }

    static LigneHistorique resumer(Tournoi tournoi) {
        if (tournoi.getFormat() == FormatTournoi.ELIMINATION_DIRECTE) {
            // La finale est le dernier tour, qui ne contient qu'un match
            Optional<Match> finale = tournoi.getMatchs().stream()
                    .max(Comparator.comparingInt(Match::getTour));
            String vainqueur = finale.map(Match::getVainqueur).map(Participant::getNomAffichage).orElse("");
            String finaliste = finale.map(Match::getPerdant).map(Participant::getNomAffichage).orElse("");
            List<String> classement = finale.map(m -> {
                List<String> noms = new java.util.ArrayList<>();
                if (m.getVainqueur() != null) {
                    noms.add(m.getVainqueur().getNomAffichage());
                    noms.add(m.getPerdant().getNomAffichage());
                }
                return noms;
            }).orElse(List.of());
            return new LigneHistorique(tournoi.getCode(), tournoi.getNom(), tournoi.getSport(),
                    vainqueur, finaliste, tournoi.getDateFin(), classement);
        }

        Classement classement = ClassementService.calculer(tournoi);
        List<LigneClassement> lignes = classement.getLignes();
        String vainqueur = lignes.isEmpty() ? "" : lignes.get(0).getParticipant().getNomAffichage();
        String finaliste = lignes.size() < 2 ? "" : lignes.get(1).getParticipant().getNomAffichage();
        List<String> noms = lignes.stream().map(l -> l.getParticipant().getNomAffichage()).toList();
        return new LigneHistorique(tournoi.getCode(), tournoi.getNom(), tournoi.getSport(),
                vainqueur, finaliste, tournoi.getDateFin(), noms);
    }
}
