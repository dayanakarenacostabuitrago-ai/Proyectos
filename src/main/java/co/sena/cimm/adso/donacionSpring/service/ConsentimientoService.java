package co.sena.cimm.adso.donacionSpring.service;

import co.sena.cimm.adso.donacionSpring.dto.request.ConsentimientoRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.ConsentimientoResponse;

import java.util.List;

public interface ConsentimientoService {

    void registrarFirma(ConsentimientoRequest request);

    boolean verificarConsentimiento(Long idDonante);

    String obtenerFirma(Long idDonante);

    List<ConsentimientoResponse> listarPorDonante(Long idDonante);
}
