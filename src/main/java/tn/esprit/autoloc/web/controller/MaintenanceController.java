package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IMaintenanceService;
import tn.esprit.autoloc.web.dto.MaintenanceRequest;
import tn.esprit.autoloc.web.dto.MaintenanceResponse;
import tn.esprit.autoloc.web.mapper.DtoMapper;

import java.util.List;

@RestController
@RequestMapping("/maintenances")
@RequiredArgsConstructor
@Tag(name = "Maintenances", description = "Gestion : Maintenances")
public class MaintenanceController {

    private final IMaintenanceService maintenanceService;
    private final DtoMapper mapper;

    @Operation(summary = "Lister : Maintenances")
    @GetMapping
    public List<MaintenanceResponse> findAll() {
        return maintenanceService.findAll().stream().map(mapper::toMaintenanceResponse).toList();
    }

    @Operation(summary = "Consulter : Maintenances")
    @GetMapping("/{id}")
    public MaintenanceResponse findById(@PathVariable Long id) {
        return mapper.toMaintenanceResponse(maintenanceService.findById(id));
    }

    @Operation(summary = "Ajouter : Maintenances")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MaintenanceResponse create(@RequestBody @Valid MaintenanceRequest request) {
        return mapper.toMaintenanceResponse(maintenanceService.create(mapper.toEntity(request)));
    }

    @Operation(summary = "Modifier : Maintenances")
    @PutMapping("/{id}")
    public MaintenanceResponse update(@PathVariable Long id, @RequestBody @Valid MaintenanceRequest request) {
        return mapper.toMaintenanceResponse(maintenanceService.update(id, mapper.toEntity(request)));
    }

    @Operation(summary = "Supprimer : Maintenances")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        maintenanceService.deleteById(id);
    }
}
