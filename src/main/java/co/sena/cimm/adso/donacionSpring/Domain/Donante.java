package co.sena.cimm.adso.donacionSpring.Domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "Donors")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Donante {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdDonante")
    private Long idDonante;

    @Column(name = "Nombres", nullable = false, length = 100)
    private String nombres;

    @Column(name = "Apellidos", nullable = false, length = 100)
    private String apellidos;

    @Column(name = "Documento", nullable = false, unique = true, length = 20)
    private String documento;

    @Column(name = "FechaNacimiento", nullable = false)
    private LocalDate fechaNacimiento;

    @Column(name = "TipoSangre", nullable = false, length = 5)
    private String tipoSangre;

    @Column(name = "Peso", nullable = false)
    private Double peso;

    @Column(name = "Telefono", length = 20)
    private String telefono;

    @Column(name = "Correo", length = 100)
    private String correo;

    @Column(name = "Direccion", length = 200)
    private String direccion;

    @Column(name = "FechaUltimaDonacion")
    private LocalDate fechaUltimaDonacion;

    @Column(name = "AceptaConsentimiento", nullable = false)
    private Boolean aceptaConsentimiento;

    @Column(name = "FirmaConsentimiento", columnDefinition = "NVARCHAR(MAX)")
    private String firmaConsentimiento;

    @Column(name = "CreatedAt")
    private LocalDateTime createdAt;

    @Column(name = "UpdatedAt")
    private LocalDateTime updatedAt;
}