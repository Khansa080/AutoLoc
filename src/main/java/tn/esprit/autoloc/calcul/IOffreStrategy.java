package tn.esprit.autoloc.calcul;

public interface IOffreStrategy {

    /** Calcule le tarif total d'un vehicule pour un nombre de jours donne. */
    double calculer(double tarifJournalier, int nbJours);
}
