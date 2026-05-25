package co.sena.cimm.adso.donacionSpring.audit;

import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Servicio de auditoría. Cada llamada persiste un registro en AuditLog.
 * Usa Propagation.REQUIRES_NEW para que la auditoría se grabe aunque
 * la transacción principal haga rollback (no pierde el rastro de errores).
 */
@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private static final Logger log = LoggerFactory.getLogger(AuditLogServiceImpl.class);

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void registrar(String entidad, Long idEntidad, String operacion, String descripcion) {
        String usuario = resolverUsuario();

        AuditLog audit = AuditLog.builder()
                .entidad(entidad)
                .idEntidad(idEntidad)
                .operacion(operacion)
                .descripcion(descripcion)
                .usuario(usuario)
                .fechaHora(LocalDateTime.now())
                .build();

        auditLogRepository.save(audit);
        log.debug("Auditoría registrada → [{}/{}] {} por {}", entidad, idEntidad, operacion, usuario);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> consultarPorEntidad(String entidad, Long idEntidad) {
        return auditLogRepository.findByEntidadAndIdEntidadOrderByFechaHoraDesc(entidad, idEntidad);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AuditLog> consultarTodos() {
        return auditLogRepository.findAll();
    }

    // ── Privado ──────────────────────────────────────────────────────────────

    private String resolverUsuario() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal())) {
            return auth.getName();
        }
        return "sistema";
    }
}
