package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IClientService;
import tn.esprit.autoloc.web.dto.ClientRequest;
import tn.esprit.autoloc.web.dto.ClientResponse;
import tn.esprit.autoloc.web.mapper.DtoMapper;

import java.util.List;

@RestController
@RequestMapping("/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "Gestion : Clients")
public class ClientController {

    private final IClientService clientService;
    private final DtoMapper mapper;

    @Operation(summary = "Lister : Clients")
    @GetMapping
    public List<ClientResponse> findAll() {
        return clientService.findAll().stream().map(mapper::toClientResponse).toList();
    }

    @Operation(summary = "Consulter : Clients")
    @GetMapping("/{id}")
    public ClientResponse findById(@PathVariable Long id) {
        return mapper.toClientResponse(clientService.findById(id));
    }

    @Operation(summary = "Ajouter : Clients")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientResponse create(@RequestBody @Valid ClientRequest request) {
        return mapper.toClientResponse(clientService.create(mapper.toEntity(request)));
    }

    @Operation(summary = "Modifier : Clients")
    @PutMapping("/{id}")
    public ClientResponse update(@PathVariable Long id, @RequestBody @Valid ClientRequest request) {
        return mapper.toClientResponse(clientService.update(id, mapper.toEntity(request)));
    }

    @Operation(summary = "Supprimer : Clients")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        clientService.deleteById(id);
    }
}
