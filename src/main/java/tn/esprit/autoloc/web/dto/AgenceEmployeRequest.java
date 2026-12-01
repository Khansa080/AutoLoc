package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.RoleEmploye;

/** Employe imbrique dans une mise a jour d'agence (PUT /agences/{id}/avec-employes). */
public record AgenceEmployeRequest(String nom, String prenom, RoleEmploye role) {}
