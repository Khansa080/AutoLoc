package tn.esprit.autoloc.service;

import tn.esprit.autoloc.calcul.VehiculeOffre;

/** Interface separee (ISP) : seule l'implementation complete sait simuler. */
public interface IAgenceSimulationService {

    String simuler(Long idAgence, int nbJours, VehiculeOffre offre);
}
