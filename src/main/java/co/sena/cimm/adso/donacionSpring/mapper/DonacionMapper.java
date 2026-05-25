package co.sena.cimm.adso.donacionSpring.mapper;

import co.sena.cimm.adso.donacionSpring.Domain.Donacion;
import co.sena.cimm.adso.donacionSpring.dto.request.DonacionRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.DonacionResponse;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface DonacionMapper {

    // El servicio asigna el donante completo; aquí solo ignoramos campos que no
    // vienen del request
    @Mapping(target = "idDonacion", ignore = true)
    @Mapping(target = "codigoDonacion", ignore = true)
    @Mapping(target = "donante", ignore = true)
    @Mapping(target = "fechaDonacion", ignore = true)
    Donacion toEntity(DonacionRequest request);

    @Mapping(target = "idDonante", source = "donante.idDonante")
    @Mapping(target = "nombreDonante", expression = "java(entity.getDonante().getNombres() + \" \" + entity.getDonante().getApellidos())")
    DonacionResponse toResponse(Donacion entity);
}
