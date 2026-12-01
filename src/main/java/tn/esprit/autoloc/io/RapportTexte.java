package tn.esprit.autoloc.io;

import java.util.Locale;

public class RapportTexte implements IRapport {

    @Override
    public String generer(String entete, double total) {
        return entete + "\nTotal des tarifs : " + String.format(Locale.US, "%.2f", total) + " TND";
    }
}
