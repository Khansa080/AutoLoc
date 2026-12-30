package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IEmployeService;
import tn.esprit.autoloc.web.dto.EmployeRequest;
import tn.esprit.autoloc.web.dto.EmployeResponse;
import tn.esprit.autoloc.web.mapper.DtoMapper;

import java.util.List;

@RestController
@RequestMapping("/employes")
@RequiredArgsConstructor
@Tag(name = "Employes", description = "Gestion : Employes")
public class EmployeController {

    private final IEmployeService employeService;
    private final DtoMapper mapper;

    @Operation(summary = "Lister : Employes")
    @GetMapping
    public List<EmployeResponse> findAll() {
        return employeService.findAll().stream().map(mapper::toEmployeResponse).toList();
    }

    @Operation(summary = "Consulter : Employes")
    @GetMapping("/{id}")
    public EmployeResponse findById(@PathVariable Long id) {
        return mapper.toEmployeResponse(employeService.findById(id));
    }

    @Operation(summary = "Ajouter : Employes")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EmployeResponse create(@RequestBody @Valid EmployeRequest request) {
        return mapper.toEmployeResponse(employeService.create(mapper.toEntity(request)));
    }

    @Operation(summary = "Modifier : Employes")
    @PutMapping("/{id}")
    public EmployeResponse update(@PathVariable Long id, @RequestBody @Valid EmployeRequest request) {
        return mapper.toEmployeResponse(employeService.update(id, mapper.toEntity(request)));
    }

    @Operation(summary = "Supprimer : Employes")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        employeService.deleteById(id);
    }
}
