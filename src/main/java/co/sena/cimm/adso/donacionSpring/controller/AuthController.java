package co.sena.cimm.adso.donacionSpring.controller;

import co.sena.cimm.adso.donacionSpring.Domain.Usuario;
import co.sena.cimm.adso.donacionSpring.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDateTime;

@Controller
@RequiredArgsConstructor
public class AuthController {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    // ── GET /login ──────────────────────────────────────────────────────────
    @GetMapping("/login")
    public String loginPage(
            @RequestParam(required = false) String error,
            @RequestParam(required = false) String logout,
            Model model) {

        if (error != null) {
            model.addAttribute("errorMsg", "Usuario o contraseña incorrectos.");
        }
        if (logout != null) {
            model.addAttribute("logoutMsg", "Sesión cerrada correctamente.");
        }
        return "login";
    }

    // ── GET /auth/register — solo ADMIN ────────────────────────────────────
    @GetMapping("/auth/register")
    public String registerPage() {
        return "redirect:/login";
    }

    // ── POST /auth/register — solo ADMIN ───────────────────────────────────
    @PostMapping("/auth/register")
    public String register() {
        return "redirect:/login";
    }
}
