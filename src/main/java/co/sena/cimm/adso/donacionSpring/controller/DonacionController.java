package co.sena.cimm.adso.donacionSpring.controller;

import co.sena.cimm.adso.donacionSpring.dto.request.DonacionRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.DonacionResponse;
import co.sena.cimm.adso.donacionSpring.service.DonacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/donaciones")
@RequiredArgsConstructor
@Tag(name = "Donaciones", description = "Registro de donaciones y consulta de historial")
public class DonacionController {

        private final DonacionService donacionService;

        // ── POST /api/donaciones ───────────────────────────────────────────────
        @Operation(summary = "Registrar donación", description = "Registra una nueva donación. Ejecuta todas las validaciones médicas: "
                        +
                        "edad mínima 18 años, peso mínimo 50 kg, intervalo de 3 meses y consentimiento firmado. " +
                        "Actualiza automáticamente el inventario de sangre.")
        @ApiResponses({
                        @ApiResponse(responseCode = "201", description = "Donación registrada exitosamente"),
                        @ApiResponse(responseCode = "404", description = "Donante no encontrado"),
                        @ApiResponse(responseCode = "422", description = "Donante no apto para donar o sin consentimiento"),
                        @ApiResponse(responseCode = "400", description = "Datos inválidos")
        })
        @PostMapping
        public ResponseEntity<DonacionResponse> registrar(
                        @Valid @RequestBody DonacionRequest request) {
                DonacionResponse response = donacionService.registrar(request);
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
        }

        // ── GET /api/donaciones ────────────────────────────────────────────────
        @Operation(summary = "Listar todas las donaciones")
        @ApiResponse(responseCode = "200", description = "Historial completo de donaciones")
        @GetMapping
        public ResponseEntity<List<DonacionResponse>> listarTodos() {
                return ResponseEntity.ok(donacionService.listarTodos());
        }

        // ── GET /api/donaciones/{id} ───────────────────────────────────────────
        @Operation(summary = "Buscar donación por ID")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Donación encontrada"),
                        @ApiResponse(responseCode = "404", description = "Donación no encontrada")
        })
        @GetMapping("/{id}")
        public ResponseEntity<DonacionResponse> buscarPorId(
                        @Parameter(description = "ID de la donación") @PathVariable Long id) {
                return ResponseEntity.ok(donacionService.buscarPorId(id));
        }

        // ── GET /api/donaciones/donante/{idDonante} ────────────────────────────
        @Operation(summary = "Historial de donaciones por donante", description = "Retorna todas las donaciones realizadas por un donante específico.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "Historial del donante"),
                        @ApiResponse(responseCode = "404", description = "Donante no encontrado")
        })
        @GetMapping("/donante/{idDonante}")
        public ResponseEntity<List<DonacionResponse>> buscarPorDonante(
                        @Parameter(description = "ID del donante") @PathVariable Long idDonante) {
                return ResponseEntity.ok(donacionService.buscarPorDonante(idDonante));
        }

        @Operation(summary = "Exportar historial a PDF", description = "Genera y descarga un PDF con el historial completo de donaciones.")
        @ApiResponses({
                        @ApiResponse(responseCode = "200", description = "PDF generado exitosamente"),
                        @ApiResponse(responseCode = "404", description = "No hay donaciones registradas")
        })
        @GetMapping("/exportar-pdf")
        public ResponseEntity<byte[]> exportarHistorialPdf() {
                byte[] pdfBytes = donacionService.exportarHistorialPdf();

                HttpHeaders headers = new HttpHeaders();
                headers.setContentType(MediaType.APPLICATION_PDF);
                headers.setContentDispositionFormData("filename", "historial_donaciones.pdf");
                headers.setContentLength(pdfBytes.length);

                return new ResponseEntity<>(pdfBytes, headers, HttpStatus.OK);
        }
}
