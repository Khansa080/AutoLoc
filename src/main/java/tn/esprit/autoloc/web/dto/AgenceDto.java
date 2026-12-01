package tn.esprit.autoloc.web.dto;

/** DTO plat associe a l'entite Agence (sans vehicules ni employes). */
public record AgenceDto(
        Long idAgence,
        String nom,
        String ville,
        String adresse,
        String telephone,
        int effectif
) {}
