package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Inventario;
import co.sena.cimm.adso.donacionSpring.dto.response.InventarioResponse;
import co.sena.cimm.adso.donacionSpring.exception.ResourceNotFoundException;
import co.sena.cimm.adso.donacionSpring.mapper.InventarioMapper;
import co.sena.cimm.adso.donacionSpring.repository.InventarioRepository;
import co.sena.cimm.adso.donacionSpring.service.InventarioService;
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
public class InventarioServiceImpl implements InventarioService {

    private static final Logger log = LoggerFactory.getLogger(InventarioServiceImpl.class);

    // Cada unidad de sangre equivale a 450 ml estándar
    

    private final InventarioRepository inventarioRepository;
    private final InventarioMapper inventarioMapper;

    @Override
    @Transactional(readOnly = true)
    public List<InventarioResponse> consultarInventario() {
        return inventarioRepository.findAll()
                .stream()
                .map(inventarioMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public InventarioResponse consultarPorTipoSangre(String tipoSangre) {
        Inventario inventario = inventarioRepository.findByTipoSangre(tipoSangre)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No hay registro de inventario para el tipo de sangre: " + tipoSangre));
        return inventarioMapper.toResponse(inventario);
    }

    @Override
    @Transactional
    public void actualizarInventario(String tipoSangre, Integer cantidadMl) {
        log.debug("Actualizando inventario de tipo {} con {} ml", tipoSangre, cantidadMl);

        Inventario inventario = inventarioRepository.findByTipoSangre(tipoSangre)
                .orElseGet(() -> crearRegistroNuevo(tipoSangre));

        // ✅ Cada donación = +1 unidad, los ml se acumulan independiente
        inventario.setCantidadMlTotal(inventario.getCantidadMlTotal() + cantidadMl);
        inventario.setUnidadesDisponibles(inventario.getUnidadesDisponibles() + 1);
        inventario.setUltimaActualizacion(LocalDateTime.now());

        inventarioRepository.save(inventario);
        log.info("Inventario actualizado — Tipo: {}, Total ml: {}, Unidades: {}",
                tipoSangre, inventario.getCantidadMlTotal(), inventario.getUnidadesDisponibles());
    }

    // ── Privados ───────────────────────────────────────────────────────────

    private Inventario crearRegistroNuevo(String tipoSangre) {
        log.info("Creando nuevo registro de inventario para tipo de sangre: {}", tipoSangre);
        Inventario nuevo = new Inventario();
        nuevo.setTipoSangre(tipoSangre);
        nuevo.setCantidadMlTotal(0);
        nuevo.setUnidadesDisponibles(0);
        nuevo.setUltimaActualizacion(LocalDateTime.now());
        return nuevo;
    }
}
