package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.esprit.autoloc.domain.RoleEmploye;

/** Employe imbrique dans une mise a jour d'agence (PUT /agences/{id}/avec-employes). */
public record AgenceEmployeRequest(
        @NotBlank(message = "Le nom est obligatoire")
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        String prenom,

        @NotNull(message = "Le rôle est obligatoire")
        RoleEmploye role
) {}
