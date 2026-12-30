package tn.esprit.autoloc.calcul;

import org.springframework.stereotype.Component;

@Component("weekend")
public class WeekendOffre implements IOffreStrategy {

    @Override
    public double calculer(double tarifJournalier, int nbJours) {
        return tarifJournalier * 0.80 * nbJours;   // -20 %
    }
}
