package co.sena.cimm.adso.donacionSpring.repository;

import co.sena.cimm.adso.donacionSpring.Domain.Inventario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface InventarioRepository extends JpaRepository<Inventario, Long> {

    Optional<Inventario> findByTipoSangre(String tipoSangre);

    boolean existsByTipoSangre(String tipoSangre);
}