package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Donante;
import co.sena.cimm.adso.donacionSpring.audit.AuditLogService;
import co.sena.cimm.adso.donacionSpring.dto.request.DonanteRequest;
import co.sena.cimm.adso.donacionSpring.dto.response.DonanteResponse;
import co.sena.cimm.adso.donacionSpring.exception.BusinessException;
import co.sena.cimm.adso.donacionSpring.exception.ResourceNotFoundException;
import co.sena.cimm.adso.donacionSpring.mapper.DonanteMapper;
import co.sena.cimm.adso.donacionSpring.repository.DonanteRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitarios — DonanteServiceImpl")
class DonanteServiceImplTest {

    @Mock
    private DonanteRepository donanteRepository;
    @Mock
    private DonanteMapper donanteMapper;
    @Mock
    private AuditLogService auditLogService;

    @InjectMocks
    private DonanteServiceImpl donanteService;

    private Donante donante;
    private DonanteRequest request;
    private DonanteResponse response;

    @BeforeEach
    void setUp() {
        donante = new Donante();
        donante.setIdDonante(1L);
        donante.setNombres("Carlos");
        donante.setApellidos("Pérez");
        donante.setDocumento("12345678");
        donante.setFechaNacimiento(LocalDate.of(1990, 5, 10));
        donante.setTipoSangre("O+");
        donante.setPeso(75.0);
        donante.setAceptaConsentimiento(true);

        request = new DonanteRequest();
        request.setNombres("Carlos");
        request.setApellidos("Pérez");
        request.setDocumento("12345678");
        request.setFechaNacimiento(LocalDate.of(1990, 5, 10));
        request.setTipoSangre("O+");
        request.setPeso(75.0);
        request.setAceptaConsentimiento(true);

        response = DonanteResponse.builder()
                .idDonante(1L)
                .nombres("Carlos")
                .apellidos("Pérez")
                .documento("12345678")
                .tipoSangre("O+")
                .build();
    }

    // ── registrar ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("registrar() guarda donante y registra auditoría cuando el documento es nuevo")
    void registrar_documentoNuevo_guardaYAudita() {
        when(donanteRepository.existsByDocumento("12345678")).thenReturn(false);
        when(donanteMapper.toEntity(request)).thenReturn(donante);
        when(donanteRepository.save(donante)).thenReturn(donante);
        when(donanteMapper.toResponse(donante)).thenReturn(response);

        DonanteResponse resultado = donanteService.registrar(request);

        assertThat(resultado).isNotNull();
        assertThat(resultado.getDocumento()).isEqualTo("12345678");

        verify(donanteRepository).save(donante);
        verify(auditLogService).registrar(eq("Donante"), eq(1L), eq("CREATE"), anyString());
    }

    @Test
    @DisplayName("registrar() lanza BusinessException si el documento ya existe")
    void registrar_documentoDuplicado_lanzaBusinessException() {
        when(donanteRepository.existsByDocumento("12345678")).thenReturn(true);

        assertThatThrownBy(() -> donanteService.registrar(request))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("12345678");

        verify(donanteRepository, never()).save(any());
        verify(auditLogService, never()).registrar(any(), any(), any(), any());
    }

    // ── buscarPorId ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("buscarPorId() retorna el donante cuando existe")
    void buscarPorId_existe_retornaResponse() {
        when(donanteRepository.findById(1L)).thenReturn(Optional.of(donante));
        when(donanteMapper.toResponse(donante)).thenReturn(response);

        DonanteResponse resultado = donanteService.buscarPorId(1L);

        assertThat(resultado.getIdDonante()).isEqualTo(1L);
    }

    @Test
    @DisplayName("buscarPorId() lanza ResourceNotFoundException cuando no existe")
    void buscarPorId_noExiste_lanzaException() {
        when(donanteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> donanteService.buscarPorId(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── listarTodos ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("listarTodos() retorna la lista mapeada completa")
    void listarTodos_retornaListaMapeada() {
        when(donanteRepository.findAll()).thenReturn(List.of(donante));
        when(donanteMapper.toResponse(donante)).thenReturn(response);

        List<DonanteResponse> resultado = donanteService.listarTodos();

        assertThat(resultado).hasSize(1);
        verify(donanteRepository).findAll();
    }

    // ── actualizar ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("actualizar() modifica campos y registra auditoría UPDATE")
    void actualizar_existente_actualizaYAudita() {
        when(donanteRepository.findById(1L)).thenReturn(Optional.of(donante));
        when(donanteRepository.save(any(Donante.class))).thenReturn(donante);
        when(donanteMapper.toResponse(donante)).thenReturn(response);

        donanteService.actualizar(1L, request);

        verify(donanteRepository).save(donante);
        verify(auditLogService).registrar(eq("Donante"), eq(1L), eq("UPDATE"), anyString());
    }

    @Test
    @DisplayName("actualizar() lanza ResourceNotFoundException si el donante no existe")
    void actualizar_noExiste_lanzaException() {
        when(donanteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> donanteService.actualizar(99L, request))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── eliminar ─────────────────────────────────────────────────────────────

    @Test
    @DisplayName("eliminar() borra el donante y registra auditoría DELETE")
    void eliminar_existente_eliminaYAudita() {
        when(donanteRepository.findById(1L)).thenReturn(Optional.of(donante));
        doNothing().when(donanteRepository).deleteById(1L);

        donanteService.eliminar(1L);

        verify(donanteRepository).deleteById(1L);
        verify(auditLogService).registrar(eq("Donante"), eq(1L), eq("DELETE"), anyString());
    }

    @Test
    @DisplayName("eliminar() lanza ResourceNotFoundException si el donante no existe")
    void eliminar_noExiste_lanzaException() {
        when(donanteRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> donanteService.eliminar(99L))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(donanteRepository, never()).deleteById(any());
    }
}
