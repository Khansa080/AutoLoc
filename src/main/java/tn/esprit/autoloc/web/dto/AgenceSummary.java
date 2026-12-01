package tn.esprit.autoloc.web.dto;

/** Agence sans ses vehicules (evite la recursion agence <-> vehicule). */
public record AgenceSummary(
        Long idAgence,
        String nom,
        String ville,
        String adresse,
        String telephone,
        int effectif
) {}
