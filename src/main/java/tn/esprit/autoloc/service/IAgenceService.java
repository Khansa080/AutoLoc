package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;

public interface IAgenceService extends IGenericService<Agence, Long> {

    boolean hasVehicules(Long id);

    /** Chapitre 12 : controle l'effectif de chaque agence et rapporte les incoherences. */
    void controlerEffectif();
}
