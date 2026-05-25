package co.sena.cimm.adso.donacionSpring.Domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "Consents")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Consentimiento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdConsentimiento")
    private Long idConsentimiento;

    // Relación: Muchos consentimientos pertenecen a UN donante
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "IdDonante", nullable = false)
    private Donante donante;

    @Column(name = "FechaFirma")
    private LocalDateTime fechaFirma;

    @Column(name = "FirmaData", nullable = false, columnDefinition = "NVARCHAR(MAX)")
    private String firmaData;
}