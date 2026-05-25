package co.sena.cimm.adso.donacionSpring.service.impl;

import co.sena.cimm.adso.donacionSpring.Domain.Donante;
import co.sena.cimm.adso.donacionSpring.exception.DonanteNoAptoException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

/**
 * Tests unitarios para las reglas de validación médica:
 * ValidacionEdadImpl, ValidacionPesoImpl, ValidacionIntervaloImpl.
 */
@DisplayName("Tests unitarios — Reglas de validación médica")
class ValidacionesDonanteTest {

    private Donante donante;

    @BeforeEach
    void setUp() {
        donante = new Donante();
        donante.setIdDonante(1L);
        donante.setNombres("Luis");
        donante.setApellidos("Mora");
        donante.setPeso(70.0);
        donante.setFechaNacimiento(LocalDate.now().minusYears(25)); // 25 años por defecto
        donante.setAceptaConsentimiento(true);
        donante.setFechaUltimaDonacion(null); // Primera donación por defecto
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ValidacionEdadImpl
    // ─────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("ValidacionEdadImpl")
    class EdadTests {

        private final ValidacionEdadImpl validacion = new ValidacionEdadImpl();

        @Test
        @DisplayName("pasa la validación cuando el donante tiene exactamente 18 años")
        void edad_exactamente18_pasa() {
            donante.setFechaNacimiento(LocalDate.now().minusYears(18));
            assertThatNoException().isThrownBy(() -> validacion.validar(donante));
        }

        @Test
        @DisplayName("pasa la validación cuando el donante tiene más de 18 años")
        void edad_mayorDe18_pasa() {
            donante.setFechaNacimiento(LocalDate.now().minusYears(30));
            assertThatNoException().isThrownBy(() -> validacion.validar(donante));
        }

        @Test
        @DisplayName("lanza DonanteNoAptoException cuando el donante tiene 17 años")
        void edad_menorDe18_lanzaException() {
            donante.setFechaNacimiento(LocalDate.now().minusYears(17));
            assertThatThrownBy(() -> validacion.validar(donante))
                    .isInstanceOf(DonanteNoAptoException.class)
                    .hasMessageContaining("18");
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ValidacionPesoImpl
    // ─────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("ValidacionPesoImpl")
    class PesoTests {

        private final ValidacionPesoImpl validacion = new ValidacionPesoImpl();

        @Test
        @DisplayName("pasa la validación con exactamente 50 kg")
        void peso_exactamente50_pasa() {
            donante.setPeso(50.0);
            assertThatNoException().isThrownBy(() -> validacion.validar(donante));
        }

        @Test
        @DisplayName("pasa la validación con peso mayor a 50 kg")
        void peso_mayorDe50_pasa() {
            donante.setPeso(80.0);
            assertThatNoException().isThrownBy(() -> validacion.validar(donante));
        }

        @Test
        @DisplayName("lanza DonanteNoAptoException cuando el peso es menor a 50 kg")
        void peso_menorDe50_lanzaException() {
            donante.setPeso(45.0);
            assertThatThrownBy(() -> validacion.validar(donante))
                    .isInstanceOf(DonanteNoAptoException.class)
                    .hasMessageContaining("50");
        }

        @Test
        @DisplayName("lanza DonanteNoAptoException cuando el peso es 0")
        void peso_cero_lanzaException() {
            donante.setPeso(0.0);
            assertThatThrownBy(() -> validacion.validar(donante))
                    .isInstanceOf(DonanteNoAptoException.class);
        }
    }

    // ─────────────────────────────────────────────────────────────────────────
    // ValidacionIntervaloImpl
    // ─────────────────────────────────────────────────────────────────────────

    @Nested
    @DisplayName("ValidacionIntervaloImpl")
    class IntervaloTests {

        private final ValidacionIntervaloImpl validacion = new ValidacionIntervaloImpl();

        @Test
        @DisplayName("pasa si nunca ha donado (fechaUltimaDonacion es null)")
        void intervalo_primeraVez_pasa() {
            donante.setFechaUltimaDonacion(null);
            assertThatNoException().isThrownBy(() -> validacion.validar(donante));
        }

        @Test
        @DisplayName("pasa si han transcurrido exactamente 3 meses desde la última donación")
        void intervalo_exactamente3Meses_pasa() {
            donante.setFechaUltimaDonacion(LocalDate.now().minusMonths(3));
            assertThatNoException().isThrownBy(() -> validacion.validar(donante));
        }

        @Test
        @DisplayName("pasa si han transcurrido más de 3 meses")
        void intervalo_masDe3Meses_pasa() {
            donante.setFechaUltimaDonacion(LocalDate.now().minusMonths(6));
            assertThatNoException().isThrownBy(() -> validacion.validar(donante));
        }

        @Test
        @DisplayName("lanza DonanteNoAptoException si la última donación fue hace 1 mes")
        void intervalo_hace1Mes_lanzaException() {
            donante.setFechaUltimaDonacion(LocalDate.now().minusMonths(1));
            assertThatThrownBy(() -> validacion.validar(donante))
                    .isInstanceOf(DonanteNoAptoException.class)
                    .hasMessageContaining("3 meses");
        }

        @Test
        @DisplayName("lanza DonanteNoAptoException si la última donación fue ayer")
        void intervalo_ayer_lanzaException() {
            donante.setFechaUltimaDonacion(LocalDate.now().minusDays(1));
            assertThatThrownBy(() -> validacion.validar(donante))
                    .isInstanceOf(DonanteNoAptoException.class);
        }
    }
}
