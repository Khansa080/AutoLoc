package tn.esprit.autoloc.web.dto;

import tn.esprit.autoloc.domain.RoleEmploye;

public record EmployeRequest(String nom, String prenom, RoleEmploye role, Long idAgence) {}
