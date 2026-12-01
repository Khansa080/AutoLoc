package tn.esprit.autoloc.web.dto;

import java.util.List;

public record AgenceResponse(
        Long idAgence,
        String nom,
        String ville,
        String adresse,
        String telephone,
        int effectif,
        List<VehiculeSummary> vehicules
) {}
