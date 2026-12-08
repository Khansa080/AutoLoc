package tn.esprit.autoloc.repository;

/**
 * Chapitre 12 : projection d'une agence avec son effectif declare
 * et le nombre reel d'employes rattaches.
 */
public record AgenceEffectifDto(
        Long idAgence,
        String nom,
        int effectif,
        long nbEmployes
) {

    /** L'effectif declare correspond-il au nombre reel d'employes ? */
    public boolean estCoherent() {
        return effectif == nbEmployes;
    }

    /** Message decrivant l'incoherence (a utiliser quand {@link #estCoherent()} est faux). */
    public String messageIncoherence() {
        return "\nIncoherence - Agence #" + idAgence + " (" + nom + ") : effectif = "
                + effectif + ", nombre d'employes = " + nbEmployes;
    }
}
