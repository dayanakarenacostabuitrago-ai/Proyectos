package co.sena.cimm.adso.donacionSpring.repository;

import co.sena.cimm.adso.donacionSpring.Domain.Donacion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DonacionRepository extends JpaRepository <Donacion, Long> {

    List <Donacion> findByDonanteIdDonante(Long idDonante);

    Optional <Donacion> findByCodigoDonacion(String codigoDonacion);
}