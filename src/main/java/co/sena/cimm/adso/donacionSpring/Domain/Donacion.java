package co.sena.cimm.adso.donacionSpring.Domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "Donations")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Donacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdDonacion")
    private Long idDonacion;

    @Column(name = "CodigoDonacion", nullable = false, unique = true, length = 20)
    private String codigoDonacion;

    // Relación: Muchas donaciones pertenecen a UN donante
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "IdDonante", nullable = false)
    private Donante donante;

    @Column(name = "CantidadMl", nullable = false)
    private Integer cantidadMl;

    @Column(name = "FechaDonacion")
    private LocalDateTime fechaDonacion;

    @Column(name = "Observaciones", columnDefinition = "NVARCHAR(MAX)")
    private String observaciones;
}
