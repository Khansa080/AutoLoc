package tn.esprit.autoloc.web.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.esprit.autoloc.domain.RoleEmploye;

public record EmployeRequest(
        @NotBlank(message = "Le nom est obligatoire")
        String nom,

        @NotBlank(message = "Le prénom est obligatoire")
        String prenom,

        @NotNull(message = "Le rôle est obligatoire")
        RoleEmploye role,

        @NotNull(message = "L'identifiant de l'agence est obligatoire")
        Long idAgence
) {}
