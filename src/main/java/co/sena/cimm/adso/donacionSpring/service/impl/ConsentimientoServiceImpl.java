package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Consentimiento;
import co.sena.cimm.adso.donacionSpring.Domain.Donante;
import co.sena.cimm.adso.donacionSpring.dto.request.ConsentimientoRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.ConsentimientoResponse;
import co.sena.cimm.adso.donacionSpring.exception.ResourceNotFoundException;
import co.sena.cimm.adso.donacionSpring.mapper.ConsentimientoMapper;
import co.sena.cimm.adso.donacionSpring.repository.ConsentimientoRepository;
import co.sena.cimm.adso.donacionSpring.repository.DonanteRepository;
import co.sena.cimm.adso.donacionSpring.service.ConsentimientoService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ConsentimientoServiceImpl implements ConsentimientoService {

    private static final Logger log = LoggerFactory.getLogger(ConsentimientoServiceImpl.class);

    private final ConsentimientoRepository consentimientoRepository;
    private final DonanteRepository donanteRepository;
    private final ConsentimientoMapper consentimientoMapper;

    @Override
    @Transactional
    public void registrarFirma(ConsentimientoRequest request) {
        log.debug("Registrando firma de consentimiento para donante id: {}", request.getIdDonante());

        Donante donante = donanteRepository.findById(request.getIdDonante())
                .orElseThrow(() -> new ResourceNotFoundException("Donante", request.getIdDonante()));

        // Guardar registro histórico del consentimiento
        Consentimiento consentimiento = new Consentimiento();
        consentimiento.setDonante(donante);
        consentimiento.setFirmaData(request.getFirmaData());
        consentimiento.setFechaFirma(LocalDateTime.now());
        consentimientoRepository.save(consentimiento);

        // Actualizar también el campo de firma en el donante
        donante.setAceptaConsentimiento(true);
        donante.setFirmaConsentimiento(request.getFirmaData());
        donante.setUpdatedAt(LocalDateTime.now());
        donanteRepository.save(donante);

        log.info("Consentimiento registrado para donante id: {}", request.getIdDonante());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean verificarConsentimiento(Long idDonante) {
        List<Consentimiento> consentimientos = consentimientoRepository.findByDonanteIdDonante(idDonante);
        return !consentimientos.isEmpty();
    }

    @Override
    @Transactional(readOnly = true)
    public String obtenerFirma(Long idDonante) {
        List<Consentimiento> consentimientos = consentimientoRepository.findByDonanteIdDonante(idDonante);

        if (consentimientos.isEmpty()) {
            throw new ResourceNotFoundException(
                    "No se encontró consentimiento firmado para el donante con id: " + idDonante);
        }

        // Retorna la firma del consentimiento más reciente
        return consentimientos.get(consentimientos.size() - 1).getFirmaData();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConsentimientoResponse> listarPorDonante(Long idDonante) {
        if (!donanteRepository.existsById(idDonante)) {
            throw new ResourceNotFoundException("Donante", idDonante);
        }
        return consentimientoRepository.findByDonanteIdDonante(idDonante)
                .stream()
                .map(consentimientoMapper::toResponse)
                .collect(Collectors.toList());
    }
}
