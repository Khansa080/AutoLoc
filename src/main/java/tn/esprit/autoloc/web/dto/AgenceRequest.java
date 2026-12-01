package tn.esprit.autoloc.web.dto;

import java.util.List;

/** Corps des requetes POST/PUT sur une agence. {@code employes} n'est lu que par /avec-employes. */
public record AgenceRequest(
        String nom,
        String ville,
        String adresse,
        String telephone,
        List<AgenceEmployeRequest> employes
) {}
