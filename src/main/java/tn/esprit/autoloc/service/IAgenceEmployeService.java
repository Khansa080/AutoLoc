package tn.esprit.autoloc.service;

import tn.esprit.autoloc.domain.Agence;

public interface IAgenceEmployeService {

    /** Met a jour l'agence puis insere ses nouveaux employes (structure imbriquee). */
    Agence updateAvecEmployes(Long idAgence, Agence agence);
}
