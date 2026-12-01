package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IPaiementService;
import tn.esprit.autoloc.web.dto.PaiementResponse;
import tn.esprit.autoloc.web.mapper.DtoMapper;

import java.util.List;

@RestController
@RequestMapping("/paiements")
@RequiredArgsConstructor
@Tag(name = "Paiements", description = "Consultation des paiements (lecture seule)")
public class PaiementController {

    private final IPaiementService paiementService;
    private final DtoMapper mapper;

    @Operation(summary = "Lister les paiements")
    @GetMapping
    public List<PaiementResponse> findAll() {
        return paiementService.findAll().stream().map(mapper::toPaiementResponse).toList();
    }

    @Operation(summary = "Consulter un paiement")
    @GetMapping("/{id}")
    public PaiementResponse findById(@PathVariable Long id) {
        return mapper.toPaiementResponse(paiementService.findById(id));
    }
}
