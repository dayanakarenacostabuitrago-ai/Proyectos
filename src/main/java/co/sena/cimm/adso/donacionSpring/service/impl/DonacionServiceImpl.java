package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Donacion;
import co.sena.cimm.adso.donacionSpring.Domain.Donante;
import co.sena.cimm.adso.donacionSpring.audit.AuditLogService;
import co.sena.cimm.adso.donacionSpring.dto.request.DonacionRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.DonacionResponse;
import co.sena.cimm.adso.donacionSpring.exception.ResourceNotFoundException;
import co.sena.cimm.adso.donacionSpring.mapper.DonacionMapper;
import co.sena.cimm.adso.donacionSpring.repository.DonacionRepository;
import co.sena.cimm.adso.donacionSpring.repository.DonanteRepository;
import co.sena.cimm.adso.donacionSpring.service.DonacionService;
import co.sena.cimm.adso.donacionSpring.service.InventarioService;
import co.sena.cimm.adso.donacionSpring.util.GeneradorCodigoDonacion;
import co.sena.cimm.adso.donacionSpring.util.PdfGeneratorUtil;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DonacionServiceImpl implements DonacionService {

    private static final Logger log = LoggerFactory.getLogger(DonacionServiceImpl.class);

    private final DonacionRepository donacionRepository;
    private final DonanteRepository donanteRepository;
    private final DonacionMapper donacionMapper;
    private final ValidacionDonanteImpl validacionDonante;
    private final InventarioService inventarioService;
    private final GeneradorCodigoDonacion generadorCodigo;
    private final PdfGeneratorUtil pdfGeneratorUtil;
    private final AuditLogService auditLogService; // ← AGREGADO

    @Override
    @Transactional
    public DonacionResponse registrar(DonacionRequest request) {
        log.debug("Iniciando registro de donación para donante id: {}", request.getIdDonante());

        // 1. Obtener donante
        Donante donante = donanteRepository.findById(request.getIdDonante())
                .orElseThrow(() -> new ResourceNotFoundException("Donante", request.getIdDonante()));

        // 2. Ejecutar TODAS las validaciones médicas
        validacionDonante.validarAptoParaDonar(donante);

        // 3. Construir la entidad donación
        Donacion donacion = new Donacion();
        donacion.setDonante(donante);
        donacion.setCantidadMl(request.getCantidadMl());
        donacion.setObservaciones(request.getObservaciones());
        donacion.setFechaDonacion(LocalDateTime.now());
        donacion.setCodigoDonacion(generadorCodigo.generar());

        // 4. Guardar donación
        Donacion guardada = donacionRepository.save(donacion);
        log.info("Donación registrada con código: {}", guardada.getCodigoDonacion());

        // 5. Actualizar fechaUltimaDonacion en el donante
        donante.setFechaUltimaDonacion(LocalDate.now());
        donante.setUpdatedAt(LocalDateTime.now());
        donanteRepository.save(donante);

        // 6. Actualizar inventario de sangre
        inventarioService.actualizarInventario(donante.getTipoSangre(), request.getCantidadMl());

        // 7. Registrar auditoría ← AGREGADO
        auditLogService.registrar("Donacion", guardada.getIdDonacion(), "CREATE",
                "Donación registrada con código: " + guardada.getCodigoDonacion());

        return donacionMapper.toResponse(guardada);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonacionResponse> listarTodos() {
        return donacionRepository.findAll()
                .stream()
                .map(donacionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public DonacionResponse buscarPorId(Long idDonacion) {
        Donacion donacion = donacionRepository.findById(idDonacion)
                .orElseThrow(() -> new ResourceNotFoundException("Donación", idDonacion));
        return donacionMapper.toResponse(donacion);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DonacionResponse> buscarPorDonante(Long idDonante) {
        if (!donanteRepository.existsById(idDonante)) {
            throw new ResourceNotFoundException("Donante", idDonante);
        }
        return donacionRepository.findByDonanteIdDonante(idDonante)
                .stream()
                .map(donacionMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public byte[] exportarHistorialPdf() {
        List<DonacionResponse> donaciones = listarTodos();
        if (donaciones.isEmpty()) {
            throw new ResourceNotFoundException("No existen donaciones registradas para exportar");
        }
        log.info("Generando PDF con {} donaciones", donaciones.size());
        return pdfGeneratorUtil.generarHistorialDonacionesPdf(donaciones);
    }
}