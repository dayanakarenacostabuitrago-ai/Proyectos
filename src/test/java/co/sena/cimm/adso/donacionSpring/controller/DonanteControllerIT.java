package co.sena.cimm.adso.donacionSpring.controller;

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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Tests de integración para DonanteController.
 * Usa H2 en memoria (perfil "test") y carga el contexto completo de Spring.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@TestPropertySource(locations = "classpath:application-test.properties")
@DisplayName("Tests de integración — DonanteController")
class DonanteControllerIT {

    @Autowired
    private MockMvc mockMvc;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
    }

    private DonanteRequest donanteValido() {
        DonanteRequest req = new DonanteRequest();
        req.setNombres("María");
        req.setApellidos("López");
        req.setDocumento("987654321");
        req.setFechaNacimiento(LocalDate.of(1992, 8, 20));
        req.setTipoSangre("B+");
        req.setPeso(62.0);
        req.setAceptaConsentimiento(true);
        req.setCorreo("maria@example.com");
        return req;
    }

    // ── POST /api/donantes ───────────────────────────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("POST /api/donantes → 201 cuando los datos son válidos")
    void registrar_datosValidos_retorna201() throws Exception {
        mockMvc.perform(post("/api/donantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donanteValido())))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombres").value("María"))
                .andExpect(jsonPath("$.documento").value("987654321"))
                .andExpect(jsonPath("$.idDonante").isNumber());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("POST /api/donantes → 400 cuando faltan campos obligatorios")
    void registrar_camposFaltantes_retorna400() throws Exception {
        DonanteRequest invalido = new DonanteRequest(); // sin campos requeridos

        mockMvc.perform(post("/api/donantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalido)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("POST /api/donantes → 400 cuando el documento ya está registrado")
    void registrar_documentoDuplicado_retorna400() throws Exception {
        // Primer registro
        mockMvc.perform(post("/api/donantes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(donanteValido())));

        // Segundo registro con el mismo documento
        mockMvc.perform(post("/api/donantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donanteValido())))
                .andExpect(status().isBadRequest());
    }

    // ── GET /api/donantes ────────────────────────────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("GET /api/donantes → 200 con lista de donantes")
    void listarTodos_retorna200() throws Exception {
        // Registrar uno primero
        mockMvc.perform(post("/api/donantes")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(donanteValido())));

        mockMvc.perform(get("/api/donantes"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))));
    }

    // ── GET /api/donantes/{id} ───────────────────────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("GET /api/donantes/{id} → 200 cuando el donante existe")
    void buscarPorId_existe_retorna200() throws Exception {
        // Crear y obtener el ID
        String respuesta = mockMvc.perform(post("/api/donantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donanteValido())))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(respuesta).get("idDonante").asLong();

        mockMvc.perform(get("/api/donantes/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.idDonante").value(id))
                .andExpect(jsonPath("$.nombres").value("María"));
    }

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("GET /api/donantes/{id} → 404 cuando el donante no existe")
    void buscarPorId_noExiste_retorna404() throws Exception {
        mockMvc.perform(get("/api/donantes/{id}", 9999L))
                .andExpect(status().isNotFound());
    }

    // ── PUT /api/donantes/{id} ───────────────────────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("PUT /api/donantes/{id} → 200 cuando la actualización es correcta")
    void actualizar_existente_retorna200() throws Exception {
        String respuesta = mockMvc.perform(post("/api/donantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donanteValido())))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(respuesta).get("idDonante").asLong();

        DonanteRequest actualizado = donanteValido();
        actualizado.setPeso(68.0);
        actualizado.setCorreo("nuevo@example.com");

        mockMvc.perform(put("/api/donantes/{id}", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(actualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.peso").value(68.0));
    }

    // ── DELETE /api/donantes/{id} ────────────────────────────────────────────

    @Test
    @WithMockUser(username = "admin", roles = {"ADMIN"})
    @DisplayName("DELETE /api/donantes/{id} → 204 cuando el donante existe")
    void eliminar_existente_retorna204() throws Exception {
        String respuesta = mockMvc.perform(post("/api/donantes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(donanteValido())))
                .andReturn().getResponse().getContentAsString();

        Long id = objectMapper.readTree(respuesta).get("idDonante").asLong();

        mockMvc.perform(delete("/api/donantes/{id}", id))
                .andExpect(status().isNoContent());
    }

    @Test
    @DisplayName("Acceso sin autenticación → 302 redirect a login")
    void sinAutenticacion_retorna302() throws Exception {
        mockMvc.perform(get("/api/donantes"))
                .andExpect(status().is3xxRedirection());
    }
}
