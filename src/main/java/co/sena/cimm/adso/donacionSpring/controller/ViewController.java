package co.sena.cimm.adso.donacionSpring.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controlador MVC para servir las vistas Thymeleaf.
 * NO interfiere con los endpoints REST existentes en /api/**
 */
@Controller
public class ViewController {

    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }

    @GetMapping("/donantes-view")
    public String donantes() {
        return "donantes";
    }

    @GetMapping("/donaciones-view")
    public String donaciones() {
        return "donaciones";
    }

    @GetMapping("/inventario-view")
    public String inventario() {
        return "inventario";
    }
}