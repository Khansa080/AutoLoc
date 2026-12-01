package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Contrat;
import tn.esprit.autoloc.web.dto.ContratResponse;

import java.util.List;

@Mapper(componentModel = "spring", uses = {PaiementMapper.class})
public interface ContratMapper {

    @Mapping(source = "reservation.idReservation", target = "idReservation")
    @Mapping(source = "paiements", target = "paiements")
    ContratResponse toResponse(Contrat contrat);

    List<ContratResponse> toResponseList(List<Contrat> contrats);
}
