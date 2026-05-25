package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Inventario;
import co.sena.cimm.adso.donacionSpring.dto.response.InventarioResponse;
import co.sena.cimm.adso.donacionSpring.exception.ResourceNotFoundException;
import co.sena.cimm.adso.donacionSpring.mapper.InventarioMapper;
import co.sena.cimm.adso.donacionSpring.repository.InventarioRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitarios — InventarioServiceImpl")
class InventarioServiceImplTest {

    @Mock
    private InventarioRepository inventarioRepository;
    @Mock
    private InventarioMapper inventarioMapper;

    @InjectMocks
    private InventarioServiceImpl inventarioService;

    private Inventario inventario;

    @BeforeEach
    void setUp() {
        inventario = new Inventario();
        inventario.setIdInventario(1L);
        inventario.setTipoSangre("O+");
        inventario.setCantidadMlTotal(900);
        inventario.setUnidadesDisponibles(2);
    }

    // ── actualizarInventario ─────────────────────────────────────────────────

    @Test
    @DisplayName("actualizarInventario() incrementa ml y unidades cuando el tipo ya existe")
    void actualizarInventario_tipoExistente_incrementaValores() {
        when(inventarioRepository.findByTipoSangre("O+")).thenReturn(Optional.of(inventario));
        when(inventarioRepository.save(any())).thenReturn(inventario);

        inventarioService.actualizarInventario("O+", 450);

        ArgumentCaptor<Inventario> captor = ArgumentCaptor.forClass(Inventario.class);
        verify(inventarioRepository).save(captor.capture());

        Inventario guardado = captor.getValue();
        assertThat(guardado.getCantidadMlTotal()).isEqualTo(1350); // 900 + 450
        assertThat(guardado.getUnidadesDisponibles()).isEqualTo(3); // 2 + 1
    }

    @Test
    @DisplayName("actualizarInventario() crea un registro nuevo si el tipo de sangre no existe")
    void actualizarInventario_tipoNuevo_creaRegistro() {
        when(inventarioRepository.findByTipoSangre("AB-")).thenReturn(Optional.empty());
        when(inventarioRepository.save(any())).thenAnswer(i -> i.getArgument(0));

        inventarioService.actualizarInventario("AB-", 450);

        ArgumentCaptor<Inventario> captor = ArgumentCaptor.forClass(Inventario.class);
        verify(inventarioRepository).save(captor.capture());

        Inventario nuevo = captor.getValue();
        assertThat(nuevo.getTipoSangre()).isEqualTo("AB-");
        assertThat(nuevo.getCantidadMlTotal()).isEqualTo(450);
        assertThat(nuevo.getUnidadesDisponibles()).isEqualTo(1);
    }

    // ── consultarPorTipoSangre ───────────────────────────────────────────────

    @Test
    @DisplayName("consultarPorTipoSangre() retorna response cuando existe el tipo")
    void consultarPorTipoSangre_existe_retornaResponse() {
        InventarioResponse resp = InventarioResponse.builder()
                .tipoSangre("O+").cantidadMlTotal(900).unidadesDisponibles(2).build();

        when(inventarioRepository.findByTipoSangre("O+")).thenReturn(Optional.of(inventario));
        when(inventarioMapper.toResponse(inventario)).thenReturn(resp);

        InventarioResponse resultado = inventarioService.consultarPorTipoSangre("O+");

        assertThat(resultado.getTipoSangre()).isEqualTo("O+");
        assertThat(resultado.getUnidadesDisponibles()).isEqualTo(2);
    }

    @Test
    @DisplayName("consultarPorTipoSangre() lanza ResourceNotFoundException si no existe")
    void consultarPorTipoSangre_noExiste_lanzaException() {
        when(inventarioRepository.findByTipoSangre("XYZ")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> inventarioService.consultarPorTipoSangre("XYZ"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── consultarInventario ──────────────────────────────────────────────────

    @Test
    @DisplayName("consultarInventario() retorna lista completa del repositorio")
    void consultarInventario_retornaLista() {
        when(inventarioRepository.findAll()).thenReturn(List.of(inventario));
        when(inventarioMapper.toResponse(inventario)).thenReturn(new InventarioResponse());

        List<InventarioResponse> resultado = inventarioService.consultarInventario();

        assertThat(resultado).hasSize(1);
    }
}
