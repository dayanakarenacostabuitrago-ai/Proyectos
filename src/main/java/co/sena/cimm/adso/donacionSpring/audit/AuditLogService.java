package co.sena.cimm.adso.donacionSpring.audit;

import java.util.List;

public interface AuditLogService {

    void registrar(String entidad, Long idEntidad, String operacion, String descripcion);

    List<AuditLog> consultarPorEntidad(String entidad, Long idEntidad);

    List<AuditLog> consultarTodos();
}
