package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Donante;
import co.sena.cimm.adso.donacionSpring.audit.AuditLogService;
import co.sena.cimm.adso.donacionSpring.dto.request.DonanteRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.DonanteResponse;
import co.sena.cimm.adso.donacionSpring.exception.BusinessException;
import co.sena.cimm.adso.donacionSpring.exception.ResourceNotFoundException;
import co.sena.cimm.adso.donacionSpring.mapper.DonanteMapper;
import co.sena.cimm.adso.donacionSpring.repository.DonanteRepository;
import co.sena.cimm.adso.donacionSpring.service.DonanteService;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DonanteServiceImpl implements DonanteService {

    private static final Logger log = LoggerFactory.getLogger(DonanteServiceImpl.class);

    private final DonanteRepository donanteRepository;
    private final DonanteMapper donanteMapper;
    private final AuditLogService auditLogService; // ← AGREGADO

    @Override
    public DonanteResponse registrar(DonanteRequest request) {
        log.debug("Registrando donante con documento: {}", request.getDocumento());

        if (donanteRepository.existsByDocumento(request.getDocumento())) {
            throw new BusinessException("Ya existe un donante registrado con el documento: " + request.getDocumento());
        }

        Donante donante = donanteMapper.toEntity(request);
        donante.setCreatedAt(LocalDateTime.now());
        donante.setUpdatedAt(LocalDateTime.now());

        Donante guardado = donanteRepository.save(donante);
        log.info("Donante registrado con id: {}", guardado.getIdDonante());

        // ← AGREGADO
        auditLogService.registrar("Donante", guardado.getIdDonante(), "CREATE",
                "Donante registrado con documento: " + guardado.getDocumento());

        return donanteMapper.toResponse(guardado);
    }

    @Override
    public List<DonanteResponse> listarTodos() {
        return donanteRepository.findAll()
                .stream()
                .map(donanteMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public DonanteResponse buscarPorId(Long idDonante) {
        Donante donante = donanteRepository.findById(idDonante)
                .orElseThrow(() -> new ResourceNotFoundException("Donante", idDonante));
        return donanteMapper.toResponse(donante);
    }

    @Override
    public DonanteResponse actualizar(Long idDonante, DonanteRequest request) {
        Donante existente = donanteRepository.findById(idDonante)
                .orElseThrow(() -> new ResourceNotFoundException("Donante", idDonante));

        existente.setNombres(request.getNombres());
        existente.setApellidos(request.getApellidos());
        existente.setTelefono(request.getTelefono());
        existente.setCorreo(request.getCorreo());
        existente.setDireccion(request.getDireccion());
        existente.setPeso(request.getPeso());
        existente.setAceptaConsentimiento(request.getAceptaConsentimiento());
        existente.setFirmaConsentimiento(request.getFirmaConsentimiento());
        existente.setUpdatedAt(LocalDateTime.now());

        Donante actualizado = donanteRepository.save(existente);
        log.info("Donante actualizado con id: {}", idDonante);

        // ← AGREGADO
        auditLogService.registrar("Donante", idDonante, "UPDATE", "Donante actualizado con id: " + idDonante);

        return donanteMapper.toResponse(actualizado);
    }

    @Override
    public void eliminar(Long idDonante) {
        // ← CAMBIADO: de existsById a findById para obtener el objeto y auditar
        Donante donante = donanteRepository.findById(idDonante)
                .orElseThrow(() -> new ResourceNotFoundException("Donante", idDonante));

        donanteRepository.deleteById(idDonante);
        log.info("Donante eliminado con id: {}", idDonante);

        // ← AGREGADO
        auditLogService.registrar("Donante", idDonante, "DELETE", "Donante eliminado con id: " + idDonante);
    }
}