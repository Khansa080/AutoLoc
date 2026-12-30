package tn.esprit.autoloc.calcul;

public enum VehiculeOffre {
    STANDARD("standard"),
    WEEKEND("weekend"),
    LONGUE_DUREE("longueDuree");

    private final String beanName;

    VehiculeOffre(String beanName) {
        this.beanName = beanName;
    }

    /** Nom du bean Spring de la strategie associee a cette offre. */
    public String getBeanName() {
        return beanName;
    }
}
