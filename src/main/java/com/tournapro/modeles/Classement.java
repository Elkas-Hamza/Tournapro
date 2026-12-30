package com.tournapro.modeles;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Classement d'un tournoi : la liste triée des {@link LigneClassement}.
 * Les lignes sont calculées par le service de classement à partir des matchs validés
 * (elles ne sont pas stockées : elles se recalculent à chaque validation de score).
 */
public class Classement {

    private final Tournoi tournoi;
    private final List<LigneClassement> lignes = new ArrayList<>();

    public Classement(Tournoi tournoi) {
        this.tournoi = tournoi;
    }

    public void ajouterLigne(LigneClassement ligne) {
        lignes.add(ligne);
    }

    /** Trie les lignes (meilleur en premier) et attribue les positions 1, 2, 3... */
    public void trier() {
        Collections.sort(lignes);
        for (int i = 0; i < lignes.size(); i++) {
            lignes.get(i).setPosition(i + 1);
        }
    }

    /** Premier du classement, ou {@code null} s'il est vide. */
    public LigneClassement getLeader() {
        return lignes.isEmpty() ? null : lignes.get(0);
    }

    public Tournoi getTournoi() {
        return tournoi;
    }

    public List<LigneClassement> getLignes() {
        return Collections.unmodifiableList(lignes);
    }
}
