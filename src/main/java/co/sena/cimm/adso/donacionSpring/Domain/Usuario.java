package co.sena.cimm.adso.donacionSpring.Domain;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "Users")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "IdUsuario")
    private Long idUsuario;

    @Column(name = "Username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "Password", nullable = false, length = 255)
    private String password;

    @Column(name = "Email", length = 100)
    private String email;

    @Column(name = "NombreCompleto", length = 150)
    private String nombreCompleto;

    @Column(name = "Rol", nullable = false, length = 20)
    private String rol = "USER";

    @Column(name = "Activo", nullable = false)
    private Boolean activo = true;

    @Column(name = "CreatedAt")
    private LocalDateTime createdAt;
}