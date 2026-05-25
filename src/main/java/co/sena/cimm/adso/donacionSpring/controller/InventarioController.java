package co.sena.cimm.adso.donacionSpring.controller;

import co.sena.cimm.adso.donacionSpring.dto.response.InventarioResponse;
import co.sena.cimm.adso.donacionSpring.service.InventarioService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/inventario")
@RequiredArgsConstructor
@Tag(name = "Inventario", description = "Control de disponibilidad de sangre por tipo")
public class InventarioController {

    private final InventarioService inventarioService;

    // ── GET /api/inventario ────────────────────────────────────────────────
    @Operation(summary = "Consultar inventario completo", description = "Retorna el stock disponible de todos los tipos de sangre: "
            +
            "O+, O-, A+, A-, B+, B-, AB+, AB-.")
    @ApiResponse(responseCode = "200", description = "Inventario completo")
    @GetMapping
    public ResponseEntity<List<InventarioResponse>> consultarInventario() {
        return ResponseEntity.ok(inventarioService.consultarInventario());
    }

    // ── GET /api/inventario/{tipoSangre} ───────────────────────────────────
    @Operation(summary = "Consultar inventario por tipo de sangre", description = "Retorna el stock disponible de un tipo de sangre específico. "
            +
            "Tipos válidos: O+, O-, A+, A-, B+, B-, AB+, AB-")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Stock del tipo de sangre"),
            @ApiResponse(responseCode = "404", description = "Tipo de sangre no encontrado en inventario")
    })
    @GetMapping("/{tipoSangre}")
    public ResponseEntity<InventarioResponse> consultarPorTipo(
            @Parameter(description = "Tipo de sangre (ej: O+, A-, AB+)") @PathVariable String tipoSangre) {
        return ResponseEntity.ok(inventarioService.consultarPorTipoSangre(tipoSangre));
    }
}
