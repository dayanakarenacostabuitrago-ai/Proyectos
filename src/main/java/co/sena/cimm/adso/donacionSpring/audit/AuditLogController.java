package co.sena.cimm.adso.donacionSpring.audit;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/auditoria")
@RequiredArgsConstructor
@Tag(name = "Auditoría", description = "Consulta del registro de cambios del sistema")
public class AuditLogController {

    private final AuditLogService auditLogService;

    @Operation(summary = "Listar todos los registros de auditoría")
    @GetMapping
    public ResponseEntity<List<AuditLog>> listarTodos() {
        return ResponseEntity.ok(auditLogService.consultarTodos());
    }

    @Operation(summary = "Consultar auditoría por entidad e ID")
    @GetMapping("/{entidad}/{id}")
    public ResponseEntity<List<AuditLog>> consultarPorEntidad(
            @PathVariable String entidad,
            @PathVariable Long id) {
        return ResponseEntity.ok(auditLogService.consultarPorEntidad(entidad, id));
    }
}
