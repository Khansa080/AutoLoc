package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import tn.esprit.autoloc.domain.Equipement;
import tn.esprit.autoloc.web.dto.EquipementResponse;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EquipementMapper {

    EquipementResponse toResponse(Equipement equipement);

    List<EquipementResponse> toResponseList(List<Equipement> equipements);
}
