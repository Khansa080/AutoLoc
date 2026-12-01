package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Vehicule;
import tn.esprit.autoloc.web.dto.VehiculeResponse;
import tn.esprit.autoloc.web.dto.VehiculeSummary;

import java.util.List;

@Mapper(componentModel = "spring", uses = {AgenceMapper.class, EquipementMapper.class})
public interface VehiculeMapper {

    @Mapping(target = "agence", source = "agence")
    @Mapping(target = "equipements", source = "equipements")
    VehiculeResponse toResponse(Vehicule vehicule);

    @Mapping(target = "equipements", source = "equipements")
    VehiculeSummary toSummary(Vehicule vehicule);

    List<VehiculeResponse> toResponseList(List<Vehicule> vehicules);

    List<VehiculeSummary> toSummaryList(List<Vehicule> vehicules);
}
