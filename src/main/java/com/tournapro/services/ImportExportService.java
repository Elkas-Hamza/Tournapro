package com.tournapro.services;

import com.tournapro.enumerations.FormatTournoi;
import com.tournapro.enumerations.Sport;
import com.tournapro.exceptions.BaseDeDonneesException;
import com.tournapro.exceptions.ParticipantInvalideException;
import com.tournapro.modeles.Classement;
import com.tournapro.modeles.Equipe;
import com.tournapro.modeles.Joueur;
import com.tournapro.modeles.LigneClassement;
import com.tournapro.modeles.Match;
import com.tournapro.modeles.Tournoi;
import com.tournapro.utilitaires.Csv;
import com.tournapro.utilitaires.Formats;
import com.tournapro.utilitaires.Journal;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Imports et exports : CSV des joueurs et des équipes, résultats et classements en CSV,
 * rapport de compétition en TXT. Les lectures et écritures utilisent Files, BufferedReader
 * et BufferedWriter (API d'entrées-sorties Java).
 */
public class ImportExportService {

    private static final String BOM = "\uFEFF";

    private final ParticipantService participants = new ParticipantService();
    private final TournoiService tournois = new TournoiService();
    private final ClassementService classements = new ClassementService();
    private final MatchService matchs = new MatchService();

    /**
     * Importe des joueurs. En-tête attendu : nom;prenom;licence;sport (+ club;courriel;telephone facultatifs).
     * Les lignes en erreur sont ignorées et signalées dans le rapport.
     */
    public RapportImport importerJoueurs(Path fichier) throws IOException, BaseDeDonneesException {
        int traitees = 0;
        int reussies = 0;
        List<String> erreurs = new ArrayList<>();
        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            Map<String, Integer> colonnes = lireEntete(lecteur, "nom", "prenom", "licence", "sport");
            String ligne;
            int numero = 1;
            while ((ligne = lecteur.readLine()) != null) {
                numero++;
                if (ligne.isBlank()) {
                    continue;
                }
                traitees++;
                List<String> champs = Csv.lire(ligne);
                try {
                    participants.creerJoueur(new DonneesJoueur(
                            valeur(champs, colonnes, "licence"),
                            valeur(champs, colonnes, "nom"),
                            valeur(champs, colonnes, "prenom"),
                            sportDe(valeur(champs, colonnes, "sport")),
                            valeur(champs, colonnes, "courriel"),
                            valeur(champs, colonnes, "telephone"),
                            valeur(champs, colonnes, "club"),
                            null));
                    reussies++;
                } catch (ParticipantInvalideException | IllegalArgumentException e) {
                    erreurs.add("Ligne " + numero + " : " + e.getMessage());
                }
            }
        }
        RapportImport rapport = new RapportImport(traitees, reussies, erreurs);
        Journal.information("Import joueurs « " + fichier.getFileName() + " » : " + reussies + "/" + traitees + " lignes.");
        return rapport;
    }

    /**
     * Importe des équipes. En-tête attendu : code;nom;capitaine;club.
     * « capitaine » est le numéro de licence d'un joueur existant : il devient le premier membre
     * et le capitaine, et le sport de l'équipe est celui du joueur.
     */
    public RapportImport importerEquipes(Path fichier) throws IOException, BaseDeDonneesException {
        Map<String, Joueur> joueursParLicence = participants.listerJoueurs().stream()
                .collect(Collectors.toMap(Joueur::getLicence, j -> j, (a, b) -> a));
        int traitees = 0;
        int reussies = 0;
        List<String> erreurs = new ArrayList<>();
        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            Map<String, Integer> colonnes = lireEntete(lecteur, "code", "nom", "capitaine");
            String ligne;
            int numero = 1;
            while ((ligne = lecteur.readLine()) != null) {
                numero++;
                if (ligne.isBlank()) {
                    continue;
                }
                traitees++;
                List<String> champs = Csv.lire(ligne);
                String licenceCapitaine = valeur(champs, colonnes, "capitaine");
                Joueur capitaine = joueursParLicence.get(licenceCapitaine);
                if (capitaine == null) {
                    erreurs.add("Ligne " + numero + " : capitaine « " + licenceCapitaine + " » introuvable parmi les joueurs.");
                    continue;
                }
                try {
                    Equipe equipe = participants.creerEquipe(new DonneesEquipe(
                            valeur(champs, colonnes, "code"),
                            valeur(champs, colonnes, "nom"),
                            capitaine.getSport(),
                            valeur(champs, colonnes, "club")));
                    participants.ajouterMembre(equipe.getId(), capitaine.getId());
                    reussies++;
                } catch (ParticipantInvalideException e) {
                    erreurs.add("Ligne " + numero + " : " + e.getMessage());
                }
            }
        }
        RapportImport rapport = new RapportImport(traitees, reussies, erreurs);
        Journal.information("Import équipes « " + fichier.getFileName() + " » : " + reussies + "/" + traitees + " lignes.");
        return rapport;
    }

    /** Exporte le classement d'un tournoi en CSV. */
    public void exporterClassement(Long tournoiId, Path fichier) throws IOException, BaseDeDonneesException {
        Classement classement = classements.classer(tournoiId);
        try (BufferedWriter ecrivain = Files.newBufferedWriter(fichier, StandardCharsets.UTF_8)) {
            ecrivain.write(Csv.ecrire("position", "participant", "joues", "victoires", "nuls", "defaites",
                    "buts_pour", "buts_contre", "difference", "points"));
            ecrivain.newLine();
            for (LigneClassement ligne : classement.getLignes()) {
                ecrivain.write(Csv.ecrire(ligne.getPosition(), ligne.getParticipant().getNomAffichage(),
                        ligne.getJoues(), ligne.getVictoires(), ligne.getNuls(), ligne.getDefaites(),
                        ligne.getButsPour(), ligne.getButsContre(), ligne.getDifference(), ligne.getPoints()));
                ecrivain.newLine();
            }
        }
        Journal.information("Export classement du tournoi " + tournoiId + " vers " + fichier.getFileName());
    }

    /** Exporte tous les matchs (scores et horaires) en CSV. */
    public int exporterResultats(Path fichier) throws IOException, BaseDeDonneesException {
        List<Match> liste = matchs.lister();
        try (BufferedWriter ecrivain = Files.newBufferedWriter(fichier, StandardCharsets.UTF_8)) {
            ecrivain.write(Csv.ecrire("match", "tournoi", "tour", "rencontre", "score", "statut", "date", "terrain"));
            ecrivain.newLine();
            for (Match m : liste) {
                ecrivain.write(Csv.ecrire(m.getCode(), m.getTournoi().getNom(), m.getTour(),
                        m.getNomParticipant1() + " vs " + m.getNomParticipant2(), m.getScoreAffichage(),
                        m.getStatut().getLibelle(), Formats.horaire(m.getDateHeure()),
                        m.getTerrain() == null ? "" : m.getTerrain()));
                ecrivain.newLine();
            }
        }
        Journal.information("Export de " + liste.size() + " matchs vers " + fichier.getFileName());
        return liste.size();
    }

    /** Rapport texte complet d'un tournoi : informations, résultats et classement ou vainqueur. */
    public void exporterRapport(Long tournoiId, Path fichier) throws IOException, BaseDeDonneesException {
        Tournoi tournoi = tournois.trouver(tournoiId)
                .orElseThrow(() -> new IllegalArgumentException("Tournoi introuvable."));
        List<String> lignes = new ArrayList<>();
        lignes.add("TOURNAPRO - RAPPORT DE COMPETITION");
        lignes.add("=".repeat(60));
        lignes.add("Tournoi    : " + tournoi.getNom());
        lignes.add("Code       : " + tournoi.getCode());
        lignes.add("Discipline : " + tournoi.getSport().getLibelle());
        lignes.add("Format     : " + tournoi.getFormat().getLibelle());
        lignes.add("Période    : " + Formats.date(tournoi.getDateDebut()) + " au " + Formats.date(tournoi.getDateFin()));
        lignes.add("Lieu       : " + (tournoi.getLieu() == null ? "-" : tournoi.getLieu()));
        lignes.add("Statut     : " + tournoi.getStatut().getLibelle());
        lignes.add("Inscrits   : " + tournoi.getNombreParticipants() + " / " + tournoi.getCapaciteMax());
        lignes.add("");
        lignes.add("RESULTATS");
        lignes.add("-".repeat(60));
        List<Match> valides = tournoi.getMatchs().stream()
                .filter(m -> m.getStatut() == com.tournapro.enumerations.StatutMatch.VALIDE)
                .toList();
        if (valides.isEmpty()) {
            lignes.add("Aucun résultat validé.");
        }
        for (Match m : valides) {
            lignes.add(String.format("%-6s tour %d : %s  %s", m.getCode(), m.getTour(),
                    m.getNomParticipant1() + " vs " + m.getNomParticipant2(), m.getScoreAffichage()));
        }
        lignes.add("");
        if (tournoi.getFormat() == FormatTournoi.CHAMPIONNAT) {
            lignes.add("CLASSEMENT");
            lignes.add("-".repeat(60));
            for (LigneClassement l : classements.classer(tournoiId).getLignes()) {
                lignes.add(String.format("%2d. %-30s %2d pts  (%d V, %d N, %d D)", l.getPosition(),
                        l.getParticipant().getNomAffichage(), l.getPoints(), l.getVictoires(), l.getNuls(), l.getDefaites()));
            }
        } else {
            lignes.add("TABLEAU");
            lignes.add("-".repeat(60));
            lignes.add(tournoi.getMatchs().stream()
                    .max(java.util.Comparator.comparingInt(Match::getTour))
                    .map(f -> f.getVainqueur() == null ? "Vainqueur : à déterminer"
                            : "Vainqueur : " + f.getVainqueur().getNomAffichage())
                    .orElse("Vainqueur : à déterminer"));
        }

        try (BufferedWriter ecrivain = Files.newBufferedWriter(fichier, StandardCharsets.UTF_8)) {
            for (String ligne : lignes) {
                ecrivain.write(ligne);
                ecrivain.newLine();
            }
        }
        Journal.information("Rapport du tournoi " + tournoi.getCode() + " écrit dans " + fichier.getFileName());
    }

    /** Dernières lignes du journal des opérations, de la plus ancienne à la plus récente. */
    public List<String> lireJournal(int maximum) throws IOException {
        Path fichier = Journal.fichier();
        if (!Files.exists(fichier)) {
            return List.of();
        }
        java.util.ArrayDeque<String> dernieres = new java.util.ArrayDeque<>();
        try (BufferedReader lecteur = Files.newBufferedReader(fichier, StandardCharsets.UTF_8)) {
            String ligne;
            while ((ligne = lecteur.readLine()) != null) {
                dernieres.addLast(ligne);
                if (dernieres.size() > maximum) {
                    dernieres.removeFirst();
                }
            }
        }
        return new ArrayList<>(dernieres);
    }

    /** Lit l'en-tête et vérifie que les colonnes obligatoires sont présentes. */
    private static Map<String, Integer> lireEntete(BufferedReader lecteur, String... obligatoires) throws IOException {
        String entete = lecteur.readLine();
        if (entete == null) {
            throw new IOException("Le fichier est vide.");
        }
        entete = entete.replace(BOM, "");
        Map<String, Integer> colonnes = new HashMap<>();
        List<String> noms = Csv.lire(entete);
        for (int i = 0; i < noms.size(); i++) {
            colonnes.put(noms.get(i).toLowerCase(java.util.Locale.FRENCH), i);
        }
        for (String obligatoire : obligatoires) {
            if (!colonnes.containsKey(obligatoire)) {
                throw new IOException("Colonne obligatoire manquante : " + obligatoire
                        + " (en-tête attendu : " + String.join(";", obligatoires) + ")");
            }
        }
        return colonnes;
    }

    private static String valeur(List<String> champs, Map<String, Integer> colonnes, String nom) {
        Integer index = colonnes.get(nom);
        if (index == null || index >= champs.size()) {
            return "";
        }
        return champs.get(index);
    }

    private static Sport sportDe(String texte) {
        for (Sport sport : Sport.values()) {
            if (sport.name().equalsIgnoreCase(texte) || sport.getLibelle().equalsIgnoreCase(texte)) {
                return sport;
            }
        }
        throw new IllegalArgumentException("Sport inconnu : « " + texte + " »");
    }
}
