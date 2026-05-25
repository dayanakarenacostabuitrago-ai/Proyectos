package co.sena.cimm.adso.donacionSpring.audit;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AuditLogRepository extends JpaRepository<AuditLog, Long> {

    List<AuditLog> findByEntidadAndIdEntidadOrderByFechaHoraDesc(String entidad, Long idEntidad);

    List<AuditLog> findByUsuarioOrderByFechaHoraDesc(String usuario);

    List<AuditLog> findByEntidadOrderByFechaHoraDesc(String entidad);
}
