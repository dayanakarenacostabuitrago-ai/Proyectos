package co.sena.cimm.adso.donacionSpring.repository;

import co.sena.cimm.adso.donacionSpring.Domain.Consentimiento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsentimientoRepository extends JpaRepository <Consentimiento, Long> {

    List <Consentimiento> findByDonanteIdDonante(Long idDonante);
}