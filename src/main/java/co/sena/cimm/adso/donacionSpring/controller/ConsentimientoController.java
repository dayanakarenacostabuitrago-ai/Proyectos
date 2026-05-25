package co.sena.cimm.adso.donacionSpring.controller;

import co.sena.cimm.adso.donacionSpring.dto.request.ConsentimientoRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.ConsentimientoResponse;
import co.sena.cimm.adso.donacionSpring.service.ConsentimientoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/consentimientos")
@RequiredArgsConstructor
@Tag(name = "Consentimientos", description = "Firma de consentimiento informado del donante")
public class ConsentimientoController {

    private final ConsentimientoService consentimientoService;

    // ── POST /api/consentimientos ──────────────────────────────────────────
    @Operation(summary = "Registrar firma de consentimiento", description = "Registra la firma del consentimiento informado de un donante. "
            +
            "La firma puede enviarse como Base64, URL o ruta de archivo PDF.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Consentimiento registrado exitosamente"),
            @ApiResponse(responseCode = "404", description = "Donante no encontrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PostMapping
    public ResponseEntity<Map<String, String>> registrarFirma(
            @Valid @RequestBody ConsentimientoRequest request) {
        consentimientoService.registrarFirma(request);
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(Map.of("mensaje", "Consentimiento registrado exitosamente"));
    }

    // ── GET /api/consentimientos/{idDonante} ───────────────────────────────
    @Operation(summary = "Listar consentimientos por donante", description = "Retorna el historial completo de consentimientos firmados por un donante.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Lista de consentimientos"),
            @ApiResponse(responseCode = "404", description = "Donante no encontrado")
    })
    @GetMapping("/{idDonante}")
    public ResponseEntity<List<ConsentimientoResponse>> listarPorDonante(
            @Parameter(description = "ID del donante") @PathVariable Long idDonante) {
        return ResponseEntity.ok(consentimientoService.listarPorDonante(idDonante));
    }

    // ── GET /api/consentimientos/{idDonante}/verificar ─────────────────────
    @Operation(summary = "Verificar si un donante tiene consentimiento firmado")
    @ApiResponse(responseCode = "200", description = "Resultado de la verificación")
    @GetMapping("/{idDonante}/verificar")
    public ResponseEntity<Map<String, Object>> verificar(
            @Parameter(description = "ID del donante") @PathVariable Long idDonante) {
        boolean tieneFirma = consentimientoService.verificarConsentimiento(idDonante);
        return ResponseEntity.ok(Map.of(
                "idDonante", idDonante,
                "tieneConsentimiento", tieneFirma));
    }
}
