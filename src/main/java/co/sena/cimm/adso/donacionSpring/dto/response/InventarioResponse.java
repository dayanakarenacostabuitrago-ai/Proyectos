package co.sena.cimm.adso.donacionSpring.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InventarioResponse {

    private Long idInventario;
    private String tipoSangre;
    private Integer cantidadMlTotal;
    private Integer unidadesDisponibles;
    private LocalDateTime ultimaActualizacion;
}
