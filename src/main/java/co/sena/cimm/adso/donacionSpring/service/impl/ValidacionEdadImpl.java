package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Donante;
import co.sena.cimm.adso.donacionSpring.exception.DonanteNoAptoException;
import co.sena.cimm.adso.donacionSpring.service.validacionDonante;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.Period;

/**
 * Regla: el donante debe tener al menos 18 años.
 */
@Component
public class ValidacionEdadImpl implements validacionDonante {

    private static final int EDAD_MINIMA = 18;

    @Override
    public void validar(Donante donante) {
        int edad = Period.between(donante.getFechaNacimiento(), LocalDate.now()).getYears();
        if (edad < EDAD_MINIMA) {
            throw new DonanteNoAptoException(
                "debe tener al menos " + EDAD_MINIMA + " años (edad actual: " + edad + ")"
            );
        }
    }
}
