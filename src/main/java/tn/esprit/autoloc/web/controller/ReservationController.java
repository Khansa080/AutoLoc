package tn.esprit.autoloc.web.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.esprit.autoloc.service.IReservationService;
import tn.esprit.autoloc.web.dto.ReservationRequest;
import tn.esprit.autoloc.web.dto.ReservationResponse;
import tn.esprit.autoloc.web.mapper.DtoMapper;

import java.util.List;

@RestController
@RequestMapping("/reservations")
@RequiredArgsConstructor
@Tag(name = "Reservations", description = "Gestion : Reservations")
public class ReservationController {

    private final IReservationService reservationService;
    private final DtoMapper mapper;

    @Operation(summary = "Lister : Reservations")
    @GetMapping
    public List<ReservationResponse> findAll() {
        return reservationService.findAll().stream().map(mapper::toReservationResponse).toList();
    }

    @Operation(summary = "Consulter : Reservations")
    @GetMapping("/{id}")
    public ReservationResponse findById(@PathVariable Long id) {
        return mapper.toReservationResponse(reservationService.findById(id));
    }

    @Operation(summary = "Ajouter : Reservations")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservationResponse create(@RequestBody @Valid ReservationRequest request) {
        return mapper.toReservationResponse(reservationService.create(mapper.toEntity(request)));
    }

    @Operation(summary = "Modifier : Reservations")
    @PutMapping("/{id}")
    public ReservationResponse update(@PathVariable Long id, @RequestBody @Valid ReservationRequest request) {
        return mapper.toReservationResponse(reservationService.update(id, mapper.toEntity(request)));
    }

    @Operation(summary = "Supprimer : Reservations")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@PathVariable Long id) {
        reservationService.deleteById(id);
    }
}
