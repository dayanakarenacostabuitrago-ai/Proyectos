package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Donante;
import co.sena.cimm.adso.donacionSpring.exception.DonanteNoAptoException;
import co.sena.cimm.adso.donacionSpring.service.validacionDonante;
import org.springframework.stereotype.Component;

/**
 * Regla: el donante debe pesar al menos 50 kg.
 */
@Component
public class ValidacionPesoImpl implements validacionDonante {

    private static final double PESO_MINIMO = 50.0;

    @Override
    public void validar(Donante donante) {
        if (donante.getPeso() < PESO_MINIMO) {
            throw new DonanteNoAptoException(
                    "debe pesar al menos " + PESO_MINIMO + " kg (peso actual: " + donante.getPeso() + " kg)");
        }
    }
}
