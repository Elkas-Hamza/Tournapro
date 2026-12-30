package com.tournapro.modeles;

import com.tournapro.enumerations.Sport;
import com.tournapro.exceptions.ParticipantInvalideException;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/** Tests du barème du classement (victoire 3, nul 1, défaite 0, départage à la différence de buts). */
class LigneClassementTest {

    @Test
    void pointsSelonLeBareme() throws ParticipantInvalideException {
        Equipe equipe = new Equipe("EQ-1", "INSA Lyon Futsal", Sport.FUTSAL, LocalDate.now());
        LigneClassement ligne = new LigneClassement(equipe);
        ligne.enregistrerResultat(4, 2); // victoire
        ligne.enregistrerResultat(1, 1); // nul
        ligne.enregistrerResultat(0, 3); // défaite
        assertEquals(4, ligne.getPoints());
        assertEquals(3, ligne.getJoues());
        assertEquals(1, ligne.getVictoires());
        assertEquals(1, ligne.getNuls());
        assertEquals(1, ligne.getDefaites());
        assertEquals(-1, ligne.getDifference());
    }

    @Test
    void classementTrieParPointsPuisDifference() throws ParticipantInvalideException {
        Equipe a = new Equipe("EQ-1", "Alpha", Sport.FUTSAL, LocalDate.now());
        Equipe b = new Equipe("EQ-2", "Beta", Sport.FUTSAL, LocalDate.now());
        Equipe c = new Equipe("EQ-3", "Gamma", Sport.FUTSAL, LocalDate.now());

        LigneClassement ligneA = new LigneClassement(a);
        ligneA.enregistrerResultat(1, 0);
        LigneClassement ligneB = new LigneClassement(b);
        ligneB.enregistrerResultat(5, 0);
        LigneClassement ligneC = new LigneClassement(c);
        ligneC.enregistrerResultat(0, 1);

        List<LigneClassement> lignes = new ArrayList<>(List.of(ligneC, ligneA, ligneB));
        java.util.Collections.sort(lignes);
        assertSame(ligneB, lignes.get(0), "Même nombre de points : la meilleure différence gagne");
        assertSame(ligneA, lignes.get(1));
        assertSame(ligneC, lignes.get(2));
    }
}
