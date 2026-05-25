package co.sena.cimm.adso.donacionSpring.mapper;

import co.sena.cimm.adso.donacionSpring.Domain.Donante;
import co.sena.cimm.adso.donacionSpring.dto.request.DonanteRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.DonanteResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DonanteMapper {

    // Los campos de auditoría y el ID los maneja el servicio/BD
    @Mapping(target = "idDonante", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Donante toEntity(DonanteRequest request);

    DonanteResponse toResponse(Donante entity);
}
