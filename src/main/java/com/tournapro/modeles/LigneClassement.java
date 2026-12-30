package com.tournapro.modeles;

/**
 * Une ligne du classement d'un tournoi en championnat.
 *
 * <p>Barème : victoire = 3 points, nul = 1 point, défaite = 0 point.
 * Le départage se fait ensuite à la différence de buts.
 *
 * <p>{@code Comparable} : l'ordre naturel est celui du classement (meilleur en premier),
 * ce qui permet un simple {@code Collections.sort(lignes)}.
 */
public class LigneClassement implements Comparable<LigneClassement> {

    public static final int POINTS_VICTOIRE = 3;
    public static final int POINTS_NUL = 1;
    public static final int POINTS_DEFAITE = 0;

    private final Participant participant;
    private int position;
    private int joues;
    private int victoires;
    private int nuls;
    private int defaites;
    private int butsPour;
    private int butsContre;

    public LigneClassement(Participant participant) {
        this.participant = participant;
    }

    /** Met à jour les statistiques à partir d'un score validé. */
    public void enregistrerResultat(int butsMarques, int butsEncaisses) {
        joues++;
        butsPour += butsMarques;
        butsContre += butsEncaisses;
        if (butsMarques > butsEncaisses) {
            victoires++;
        } else if (butsMarques == butsEncaisses) {
            nuls++;
        } else {
            defaites++;
        }
    }

    public int getPoints() {
        return victoires * POINTS_VICTOIRE + nuls * POINTS_NUL + defaites * POINTS_DEFAITE;
    }

    public int getDifference() {
        return butsPour - butsContre;
    }

    /** Pourcentage de points obtenus par rapport au maximum possible. */
    public double getPerformance() {
        return joues == 0 ? 0 : 100.0 * getPoints() / (joues * POINTS_VICTOIRE);
    }

    @Override
    public int compareTo(LigneClassement autre) {
        if (getPoints() != autre.getPoints()) {
            return Integer.compare(autre.getPoints(), getPoints());
        }
        if (getDifference() != autre.getDifference()) {
            return Integer.compare(autre.getDifference(), getDifference());
        }
        if (butsPour != autre.butsPour) {
            return Integer.compare(autre.butsPour, butsPour);
        }
        return participant.compareTo(autre.participant);
    }

    public Participant getParticipant() {
        return participant;
    }

    public int getPosition() {
        return position;
    }

    void setPosition(int position) {
        this.position = position;
    }

    public int getJoues() {
        return joues;
    }

    public int getVictoires() {
        return victoires;
    }

    public int getNuls() {
        return nuls;
    }

    public int getDefaites() {
        return defaites;
    }

    public int getButsPour() {
        return butsPour;
    }

    public int getButsContre() {
        return butsContre;
    }
}
