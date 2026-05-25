package co.sena.cimm.adso.donacionSpring.controller;

import co.sena.cimm.adso.donacionSpring.dto.request.DonacionRequest;
import co.sena.cimm.adso.donacionSpring.dto.request.DonanteRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de integración para DonacionController.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("Tests de integración — DonacionController")
class DonacionControllerIT {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    /** Crea un donante apto en la BD y devuelve su ID */
    private Long crearDonanteApto() throws Exception {
        DonanteRequest req = new DonanteRequest();
        req.setNombres("Pedro");
        req.setApellidos("Ramírez");
        req.setDocumento("111222333");
        req.setFechaNacimiento(LocalDate.of(1988, 4, 12));
        req.setTipoSangre("O+");
        req.setPeso(75.0);
        req.setAceptaConsentimiento(true);
        req.setFirmaConsentimiento("firma_base64");

        String respuesta = mockMvc.perform(post("/api/donantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(respuesta).get("idDonante").asLong();
    }

    // ── POST /api/donaciones ─────────────────────────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("POST /api/donaciones → 201 con donante apto")
    void registrar_donanteApto_retorna201() throws Exception {
        Long idDonante = crearDonanteApto();

        DonacionRequest request = new DonacionRequest(idDonante, 450, "Donación regular");

        mockMvc.perform(post("/api/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.idDonacion").isNumber())
                .andExpect(jsonPath("$.codigoDonacion").isNotEmpty())
                .andExpect(jsonPath("$.cantidadMl").value(450))
                .andExpect(jsonPath("$.nombreDonante").value("Pedro Ramírez"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("POST /api/donaciones → 404 cuando el donante no existe")
    void registrar_donanteInexistente_retorna404() throws Exception {
        DonacionRequest request = new DonacionRequest(9999L, 450, null);

        mockMvc.perform(post("/api/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("POST /api/donaciones → 400 cuando la cantidad es inválida (fuera de rango)")
    void registrar_cantidadInvalida_retorna400() throws Exception {
        Long idDonante = crearDonanteApto();

        DonacionRequest request = new DonacionRequest(idDonante, 9999, null); // > 550 ml

        mockMvc.perform(post("/api/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("POST /api/donaciones → 422 cuando el donante no ha firmado consentimiento")
    void registrar_sinConsentimiento_retorna422() throws Exception {
        DonanteRequest req = new DonanteRequest();
        req.setNombres("Sin");
        req.setApellidos("Consentimiento");
        req.setDocumento("000111222");
        req.setFechaNacimiento(LocalDate.of(1990, 1, 1));
        req.setTipoSangre("A-");
        req.setPeso(65.0);
        req.setAceptaConsentimiento(false); // sin consentimiento
        req.setFirmaConsentimiento(null);

        String respuesta = mockMvc.perform(post("/api/donantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(req)))
                .andReturn().getResponse().getContentAsString();

        Long idDonante = objectMapper.readTree(respuesta).get("idDonante").asLong();

        DonacionRequest donacionRequest = new DonacionRequest(idDonante, 450, null);

        mockMvc.perform(post("/api/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donacionRequest)))
                .andExpect(status().isUnprocessableEntity());
    }

    // ── GET /api/donaciones ──────────────────────────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("GET /api/donaciones → 200 con lista de donaciones")
    void listarTodos_retorna200() throws Exception {
        mockMvc.perform(get("/api/donaciones"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    // ── GET /api/donaciones/{id} ─────────────────────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("GET /api/donaciones/{id} → 404 cuando no existe")
    void buscarPorId_noExiste_retorna404() throws Exception {
        mockMvc.perform(get("/api/donaciones/{id}", 9999L))
                .andExpect(status().isNotFound());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("GET /api/donaciones/{id} → 200 cuando la donación existe")
    void buscarPorId_existe_retorna200() throws Exception {
        Long idDonante = crearDonanteApto();
        DonacionRequest request = new DonacionRequest(idDonante, 450, null);

        String respuesta = mockMvc.perform(post("/api/donaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andReturn().getResponse().getContentAsString();

        Long idDonacion = objectMapper.readTree(respuesta).get("idDonacion").asLong();

        mockMvc.perform(get("/api/donaciones/{id}", idDonacion))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDonacion").value(idDonacion));
    }

    // ── GET /api/donaciones/donante/{idDonante} ──────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("GET /api/donaciones/donante/{id} → 200 con historial del donante")
    void buscarPorDonante_donanteExiste_retornaHistorial() throws Exception {
        Long idDonante = crearDonanteApto();
        DonacionRequest request = new DonacionRequest(idDonante, 450, null);

        mockMvc.perform(post("/api/donaciones")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)));

        mockMvc.perform(get("/api/donaciones/donante/{id}", idDonante))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }
}
