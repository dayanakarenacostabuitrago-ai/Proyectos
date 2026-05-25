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
public class DonacionResponse {

    private Long idDonacion;
    private String codigoDonacion;
    private Long idDonante;
    private String nombreDonante;
    private Integer cantidadMl;
    private LocalDateTime fechaDonacion;
    private String observaciones;
}
