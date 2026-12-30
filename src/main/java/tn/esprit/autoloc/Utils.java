package tn.esprit.autoloc;

public final class Utils {

    private Utils() {
    }

    /** Vrai si la chaine est renseignee (ni null, ni vide, ni composee d'espaces). */
    public static boolean isNotEmpty(String value) {
        return value != null && !value.isBlank();
    }
}
