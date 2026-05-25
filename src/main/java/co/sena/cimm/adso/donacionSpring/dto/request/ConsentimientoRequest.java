package co.sena.cimm.adso.donacionSpring.dto.request;

import jakarta.validation.constraints.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsentimientoRequest {

    @NotNull(message = "El ID del donante es obligatorio")
    private Long idDonante;

    @NotBlank(message = "La firma es obligatoria")
    private String firmaData;
}
