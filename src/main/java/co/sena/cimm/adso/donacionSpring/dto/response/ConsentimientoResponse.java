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
public class ConsentimientoResponse {

    private Long idConsentimiento;
    private Long idDonante;
    private String nombreDonante;
    private LocalDateTime fechaFirma;
    private String firmaData;
}
