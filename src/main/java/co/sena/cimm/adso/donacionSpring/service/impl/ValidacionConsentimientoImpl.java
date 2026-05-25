package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Donante;
import co.sena.cimm.adso.donacionSpring.exception.ConsentimientoNoFirmadoException;
import co.sena.cimm.adso.donacionSpring.service.validacionDonante;
import org.springframework.stereotype.Component;

/**
 * Regla: el donante debe haber aceptado y firmado el consentimiento informado.
 */
@Component
public class ValidacionConsentimientoImpl implements validacionDonante {

    @Override
    public void validar(Donante donante) {
        if (donante.getAceptaConsentimiento() == null || !donante.getAceptaConsentimiento()) {
            throw new ConsentimientoNoFirmadoException("El donante no ha aceptado el consentimiento informado");
        }
        if (donante.getFirmaConsentimiento() == null || donante.getFirmaConsentimiento().isBlank()) {
            throw new ConsentimientoNoFirmadoException("El donante no tiene firma de consentimiento registrada");
        }
    }
}
