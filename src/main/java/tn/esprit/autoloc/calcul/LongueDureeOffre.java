package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;

@Component("longueDuree")
public class LongueDureeOffre implements IOffreStrategy {

    @Override
    public double calculer(double tarifJournalier, int nbJours) {
        double total = tarifJournalier * 0.75 * nbJours;   // -25 %
        if (total > 2000) {
            total = total * 0.95;                          // -5 % supplementaire
        }
        return total;
    }
}
