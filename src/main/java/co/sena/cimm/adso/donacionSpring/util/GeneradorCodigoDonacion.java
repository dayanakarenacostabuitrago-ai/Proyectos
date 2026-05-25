package co.sena.cimm.adso.donacionSpring.util;

import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Utilidad para generar códigos únicos de donación.
 * Formato: DON-YYYYMMDD-XXXX (ej: DON-20260520-A3F9)
 */
@Component
public class GeneradorCodigoDonacion {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("yyyyMMdd");

    /**
     * Genera un código único con fecha actual + 4 caracteres aleatorios en
     * mayúsculas.
     * Ejemplo: DON-20260520-A3F9
     */
    public String generar() {
        String fecha = LocalDateTime.now().format(FORMATO_FECHA);
        String aleatorio = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 4)
                .toUpperCase();
        return "DON-" + fecha + "-" + aleatorio;
    }
}
