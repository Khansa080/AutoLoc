package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IEquipementService;
import tn.esprit.autoloc.web.dto.EquipementRequest;
import tn.esprit.autoloc.web.dto.EquipementResponse;
import tn.esprit.autoloc.web.mapper.DtoMapper;

import java.util.List;

@RestController
@RequestMapping("/equipements")
@RequiredArgsConstructor
@Tag(name = "Equipements", description = "Gestion : Equipements")
public class EquipementController {

    private final IEquipementService equipementService;
    private final DtoMapper mapper;

    @Operation(summary = "Lister : Equipements")
    @GetMapping
    public List<EquipementResponse> findAll() {
        return equipementService.findAll().stream().map(mapper::toEquipementResponse).toList();
    }

    @Operation(summary = "Consulter : Equipements")
    @GetMapping("/{id}")
    public EquipementResponse findById(@PathVariable Long id) {
        return mapper.toEquipementResponse(equipementService.findById(id));
    }

    @Operation(summary = "Ajouter : Equipements")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EquipementResponse create(@RequestBody @Valid EquipementRequest request) {
        return mapper.toEquipementResponse(equipementService.create(mapper.toEntity(request)));
    }

    @Operation(summary = "Modifier : Equipements")
    @PutMapping("/{id}")
    public EquipementResponse update(@PathVariable Long id, @RequestBody @Valid EquipementRequest request) {
        return mapper.toEquipementResponse(equipementService.update(id, mapper.toEntity(request)));
    }

    @Operation(summary = "Supprimer : Equipements")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        equipementService.deleteById(id);
    }
}
