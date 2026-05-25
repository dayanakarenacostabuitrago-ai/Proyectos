package co.sena.cimm.adso.donacionSpring.audit;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidad que registra cada operación relevante del sistema (CREATE, UPDATE,
 * DELETE).
 * Permite trazabilidad completa de cambios sobre Donantes y Donaciones.
 */
@Entity
@Table(name = "AuditLog")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuditLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdAudit")
    private Long idAudit;

    /** Nombre de la entidad afectada (Donante, Donacion, Inventario...) */
    @Column(name = "Entidad", nullable = false, length = 100)
    private String entidad;

    /** ID del registro afectado */
    @Column(name = "IdEntidad")
    private Long idEntidad;

    /** Tipo de operación: CREATE, UPDATE, DELETE */
    @Column(name = "Operacion", nullable = false, length = 20)
    private String operacion;

    /** Descripción del cambio (valores antes/después o resumen) */
    @Column(name = "Descripcion", columnDefinition = "NVARCHAR(MAX)")
    private String descripcion;

    /** Usuario que realizó la acción (username de Spring Security) */
    @Column(name = "Usuario", length = 100)
    private String usuario;

    /** Fecha y hora exacta del evento */
    @Column(name = "FechaHora", nullable = false)
    private LocalDateTime fechaHora;
}
