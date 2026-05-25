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
import co.sena.cimm.adso.donacionSpring.service.InventarioService;
import co.sena.cimm.adso.donacionSpring.util.GeneradorCodigoDonacion;
import co.sena.cimm.adso.donacionSpring.util.PdfGeneratorUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Tests unitarios — DonacionServiceImpl")
class DonacionServiceImplTest {

    @Mock private DonacionRepository donacionRepository;
    @Mock private DonanteRepository donanteRepository;
    @Mock private DonacionMapper donacionMapper;
    @Mock private ValidacionDonanteImpl validacionDonante;
    @Mock private InventarioService inventarioService;
    @Mock private GeneradorCodigoDonacion generadorCodigo;
    @Mock private PdfGeneratorUtil pdfGeneratorUtil;
    @Mock private AuditLogService auditLogService;

    @InjectMocks private DonacionServiceImpl donacionService;

    private Donante donante;
    private Donacion donacion;
    private DonacionRequest request;
    private DonacionResponse response;

    @BeforeEach
    void setUp() {
        donante = new Donante();
        donante.setIdDonante(1L);
        donante.setNombres("Ana");
        donante.setApellidos("García");
        donante.setTipoSangre("A+");
        donante.setPeso(60.0);
        donante.setFechaNacimiento(LocalDate.of(1995, 3, 15));
        donante.setAceptaConsentimiento(true);

        donacion = new Donacion();
        donacion.setIdDonacion(10L);
        donacion.setDonante(donante);
        donacion.setCantidadMl(450);
        donacion.setCodigoDonacion("DON-2024-001");
        donacion.setFechaDonacion(LocalDateTime.now());

        request = new DonacionRequest(1L, 450, "Sin observaciones");

        response = DonacionResponse.builder()
                .idDonacion(10L)
                .codigoDonacion("DON-2024-001")
                .idDonante(1L)
                .nombreDonante("Ana García")
                .cantidadMl(450)
                .build();
    }

    // ── registrar ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("registrar() flujo completo: valida, persiste, actualiza inventario y audita")
    void registrar_donanteApto_flujoCompleto() {
        when(donanteRepository.findById(1L)).thenReturn(Optional.of(donante));
        doNothing().when(validacionDonante).validarAptoParaDonar(donante);
        when(generadorCodigo.generar()).thenReturn("DON-2024-001");
        when(donacionRepository.save(any(Donacion.class))).thenReturn(donacion);
        when(donanteRepository.save(any(Donante.class))).thenReturn(donante);
        when(donacionMapper.toResponse(donacion)).thenReturn(response);

        DonacionResponse resultado = donacionService.registrar(request);

        assertThat(resultado.getCodigoDonacion()).isEqualTo("DON-2024-001");
        assertThat(resultado.getCantidadMl()).isEqualTo(450);

        verify(validacionDonante).validarAptoParaDonar(donante);
        verify(inventarioService).actualizarInventario("A+", 450);
        verify(auditLogService).registrar(eq("Donacion"), eq(10L), eq("CREATE"), anyString());
    }

    @Test
    @DisplayName("registrar() lanza ResourceNotFoundException si el donante no existe")
    void registrar_donanteNoEncontrado_lanzaException() {
        when(donanteRepository.findById(99L)).thenReturn(Optional.empty());

        request.setIdDonante(99L);
        assertThatThrownBy(() -> donacionService.registrar(request))
                .isInstanceOf(ResourceNotFoundException.class);

        verify(donacionRepository, never()).save(any());
        verify(auditLogService, never()).registrar(any(), any(), any(), any());
    }

    @Test
    @DisplayName("registrar() NO persiste si la validación médica falla")
    void registrar_validacionFalla_noGuarda() {
        when(donanteRepository.findById(1L)).thenReturn(Optional.of(donante));
        doThrow(new RuntimeException("No apto")).when(validacionDonante).validarAptoParaDonar(donante);

        assertThatThrownBy(() -> donacionService.registrar(request))
                .isInstanceOf(RuntimeException.class);

        verify(donacionRepository, never()).save(any());
    }

    // ── buscarPorId ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("buscarPorId() retorna la donación cuando existe")
    void buscarPorId_existe_retornaResponse() {
        when(donacionRepository.findById(10L)).thenReturn(Optional.of(donacion));
        when(donacionMapper.toResponse(donacion)).thenReturn(response);

        DonacionResponse resultado = donacionService.buscarPorId(10L);

        assertThat(resultado.getIdDonacion()).isEqualTo(10L);
    }

    @Test
    @DisplayName("buscarPorId() lanza ResourceNotFoundException si no existe")
    void buscarPorId_noExiste_lanzaException() {
        when(donacionRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> donacionService.buscarPorId(999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── buscarPorDonante ─────────────────────────────────────────────────────

    @Test
    @DisplayName("buscarPorDonante() retorna historial cuando el donante existe")
    void buscarPorDonante_donanteExiste_retornaLista() {
        when(donanteRepository.existsById(1L)).thenReturn(true);
        when(donacionRepository.findByDonanteIdDonante(1L)).thenReturn(List.of(donacion));
        when(donacionMapper.toResponse(donacion)).thenReturn(response);

        List<DonacionResponse> resultado = donacionService.buscarPorDonante(1L);

        assertThat(resultado).hasSize(1);
    }

    @Test
    @DisplayName("buscarPorDonante() lanza ResourceNotFoundException si el donante no existe")
    void buscarPorDonante_donanteNoExiste_lanzaException() {
        when(donanteRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> donacionService.buscarPorDonante(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    // ── listarTodos ──────────────────────────────────────────────────────────

    @Test
    @DisplayName("listarTodos() mapea todas las donaciones del repositorio")
    void listarTodos_retornaTodasLasDonaciones() {
        when(donacionRepository.findAll()).thenReturn(List.of(donacion));
        when(donacionMapper.toResponse(donacion)).thenReturn(response);

        List<DonacionResponse> resultado = donacionService.listarTodos();

        assertThat(resultado).hasSize(1);
        verify(donacionRepository).findAll();
    }
}
