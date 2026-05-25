package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Donante;
import co.sena.cimm.adso.donacionSpring.exception.DonanteNoAptoException;
import co.sena.cimm.adso.donacionSpring.service.validacionDonante;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Regla: deben pasar al menos 3 meses desde la última donación.
 */
@Component
public class ValidacionIntervaloImpl implements validacionDonante {

    private static final int MESES_MINIMOS = 3;

    @Override
    public void validar(Donante donante) {
        LocalDate ultimaDonacion = donante.getFechaUltimaDonacion();

        if (ultimaDonacion == null) {
            // Nunca ha donado: pasa la validación
            return;
        }

        long mesesTranscurridos = ChronoUnit.MONTHS.between(ultimaDonacion, LocalDate.now());

        if (mesesTranscurridos < MESES_MINIMOS) {
            long diasRestantes = ChronoUnit.DAYS.between(
                LocalDate.now(),
                ultimaDonacion.plusMonths(MESES_MINIMOS)
            );
            throw new DonanteNoAptoException(
                "deben pasar al menos " + MESES_MINIMOS + " meses entre donaciones " +
                "(faltan " + diasRestantes + " día(s))"
            );
        }
    }
}
