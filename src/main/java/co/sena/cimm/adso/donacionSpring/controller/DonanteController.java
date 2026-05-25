package co.sena.cimm.adso.donacionSpring.controller;

import co.sena.cimm.adso.donacionSpring.dto.request.DonanteRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.DonanteResponse;
import co.sena.cimm.adso.donacionSpring.service.DonanteService;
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

@RestController
@RequestMapping("/api/donantes")
@RequiredArgsConstructor
@Tag(name = "Donantes", description = "Registro y gestión de donantes")
public class DonanteController {

    private final DonanteService donanteService;

    // ── POST /api/donantes ─────────────────────────────────────────────────
    @Operation(summary = "Registrar donante", description = "Crea un nuevo donante en el sistema. El documento debe ser único.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Donante registrado exitosamente"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos o documento duplicado")
    })
    @PostMapping
    public ResponseEntity<DonanteResponse> registrar(
            @Valid @RequestBody DonanteRequest request) {
        DonanteResponse response = donanteService.registrar(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // ── GET /api/donantes ──────────────────────────────────────────────────
    @Operation(summary = "Listar todos los donantes")
    @ApiResponse(responseCode = "200", description = "Lista de donantes")
    @GetMapping
    public ResponseEntity<List<DonanteResponse>> listarTodos() {
        return ResponseEntity.ok(donanteService.listarTodos());
    }

    // ── GET /api/donantes/{id} ─────────────────────────────────────────────
    @Operation(summary = "Buscar donante por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Donante encontrado"),
            @ApiResponse(responseCode = "404", description = "Donante no encontrado")
    })
    @GetMapping("/{id}")
    public ResponseEntity<DonanteResponse> buscarPorId(
            @Parameter(description = "ID del donante") @PathVariable Long id) {
        return ResponseEntity.ok(donanteService.buscarPorId(id));
    }

    // ── PUT /api/donantes/{id} ─────────────────────────────────────────────
    @Operation(summary = "Actualizar donante", description = "Actualiza los datos permitidos: nombres, apellidos, teléfono, correo, dirección, peso, consentimiento y firma.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Donante actualizado"),
            @ApiResponse(responseCode = "404", description = "Donante no encontrado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PutMapping("/{id}")
    public ResponseEntity<DonanteResponse> actualizar(
            @Parameter(description = "ID del donante") @PathVariable Long id,
            @Valid @RequestBody DonanteRequest request) {
        return ResponseEntity.ok(donanteService.actualizar(id, request));
    }

    // ── DELETE /api/donantes/{id} ──────────────────────────────────────────
    @Operation(summary = "Eliminar donante")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Donante eliminado"),
            @ApiResponse(responseCode = "404", description = "Donante no encontrado")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(
            @Parameter(description = "ID del donante") @PathVariable Long id) {
        donanteService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
