package co.sena.cimm.adso.donacionSpring.Domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "BloodInventory")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdInventario")
    private Long idInventario;

    @Column(name = "TipoSangre", nullable = false, unique = true, length = 5)
    private String tipoSangre;

    @Column(name = "CantidadMlTotal", nullable = false)
    private Integer cantidadMlTotal;

    @Column(name = "UnidadesDisponibles", nullable = false)
    private Integer unidadesDisponibles;

    @Column(name = "UltimaActualizacion")
    private LocalDateTime ultimaActualizacion;
}