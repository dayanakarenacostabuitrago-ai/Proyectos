package co.sena.cimm.adso.donacionSpring.config;

import co.sena.cimm.adso.donacionSpring.Domain.Usuario;
import co.sena.cimm.adso.donacionSpring.repository.UsuarioRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class DataInitializer {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    @PostConstruct
    public void init() {
        if (!usuarioRepository.existsByUsername("admin")) {
            Usuario admin = new Usuario();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setEmail("admin@bloodbank.com");
            admin.setNombreCompleto("Administrador");
            admin.setRol("ADMIN");
            admin.setActivo(true);
            admin.setCreatedAt(LocalDateTime.now());
            usuarioRepository.save(admin);
            System.out.println(">>> [BloodBank] Admin creado: admin / admin123");
        }
    }
}
