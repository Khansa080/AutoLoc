package tn.esprit.autoloc.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IVehiculeService;
import tn.esprit.autoloc.web.dto.VehiculeRequest;
import tn.esprit.autoloc.web.dto.VehiculeResponse;
import tn.esprit.autoloc.web.mapper.DtoMapper;

import java.util.List;

@RestController
@RequestMapping("/vehicules")
@RequiredArgsConstructor
public class VehiculeController {

    private final IVehiculeService vehiculeService;
    private final DtoMapper mapper;

    @GetMapping
    public List<VehiculeResponse> findAll() {
        return vehiculeService.findAll().stream().map(mapper::toVehiculeResponse).toList();
    }

    @GetMapping("/{id}")
    public VehiculeResponse findById(@PathVariable Long id) {
        return mapper.toVehiculeResponse(vehiculeService.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehiculeResponse create(@RequestBody @Valid VehiculeRequest request) {
        return mapper.toVehiculeResponse(vehiculeService.create(mapper.toEntity(request)));
    }

    @PutMapping("/{id}")
    public VehiculeResponse update(@PathVariable Long id, @RequestBody @Valid VehiculeRequest request) {
        return mapper.toVehiculeResponse(vehiculeService.update(id, mapper.toEntity(request)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        vehiculeService.deleteById(id);
    }

    // Chapitre 9 : desaffectation de l'agence
    @DeleteMapping("/{id}/agence")
    public VehiculeResponse desaffecter(@PathVariable Long id) {
        return mapper.toVehiculeResponse(vehiculeService.desaffecter(id));
    }

    // Chapitre 9 : affectation d'une agence
    @PutMapping("/{idVehicule}/agence/{idAgence}")
    public VehiculeResponse affecterAgence(@PathVariable Long idVehicule, @PathVariable Long idAgence) {
        return mapper.toVehiculeResponse(vehiculeService.affecterAgence(idVehicule, idAgence));
    }

    // Chapitre 9 : affectation d'un equipement
    @PutMapping("/{idVehicule}/equipements/{idEquipement}")
    public VehiculeResponse affecterEquipement(@PathVariable Long idVehicule, @PathVariable Long idEquipement) {
        return mapper.toVehiculeResponse(vehiculeService.affecterEquipement(idVehicule, idEquipement));
    }
}
