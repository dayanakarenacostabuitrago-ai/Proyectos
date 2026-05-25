package co.sena.cimm.adso.donacionSpring.mapper;

import co.sena.cimm.adso.donacionSpring.Domain.Consentimiento;
import co.sena.cimm.adso.donacionSpring.dto.response.ConsentimientoResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ConsentimientoMapper {

    @Mapping(target = "idDonante", source = "donante.idDonante")
    @Mapping(target = "nombreDonante", expression = "java(entity.getDonante().getNombres() + \" \" + entity.getDonante().getApellidos())")
    ConsentimientoResponse toResponse(Consentimiento entity);
}
