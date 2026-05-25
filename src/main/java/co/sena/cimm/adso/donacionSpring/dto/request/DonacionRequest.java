package co.sena.cimm.adso.donacionSpring.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DonacionRequest {

    @NotNull(message = "El ID del donante es obligatorio")
    private Long idDonante;

    @NotNull(message = "La cantidad en ml es obligatoria")
    @Positive(message = "La cantidad debe ser un valor positivo")
    @Min(value = 100, message = "La cantidad mínima de donación es 100 ml")
    @Max(value = 550, message = "La cantidad máxima de donación es 550 ml")
    private Integer cantidadMl;

    private String observaciones;
}
