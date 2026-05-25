package co.sena.cimm.adso.donacionSpring.mapper;

import co.sena.cimm.adso.donacionSpring.Domain.Inventario;
import co.sena.cimm.adso.donacionSpring.dto.response.InventarioResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface InventarioMapper {

    InventarioResponse toResponse(Inventario entity);
}
