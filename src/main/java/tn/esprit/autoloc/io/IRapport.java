package tn.esprit.autoloc.io;

public interface IRapport {

    /** Construit le rapport a partir de l'en-tete et du total. */
    String generer(String entete, double total);
}
