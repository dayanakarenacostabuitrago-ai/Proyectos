package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Donante;
import co.sena.cimm.adso.donacionSpring.service.validacionDonante;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Orquestador de validaciones médicas.
 * Spring inyecta automáticamente todas las implementaciones de ValidacionDonante.
 * Para agregar una nueva regla: crear una clase que implemente ValidacionDonante
 * y anotarla con @Component — sin tocar este archivo (principio Open/Closed).
 */
@Component
@RequiredArgsConstructor
public class ValidacionDonanteImpl {

    private static final Logger log = LoggerFactory.getLogger(ValidacionDonanteImpl.class);

    // Spring inyecta todas las implementaciones de ValidacionDonante registradas
    private final List<validacionDonante> validaciones;

    public void validarAptoParaDonar(Donante donante) {
        log.debug("Ejecutando {} validaciones médicas para donante id: {}",
                validaciones.size(), donante.getIdDonante());

        validaciones.forEach(v -> v.validar(donante));

        log.info("Donante id {} pasó todas las validaciones médicas", donante.getIdDonante());
    }
}
