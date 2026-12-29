package co.com.proteccion.cis.retiros.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class SolicitudRetiroTest {

    @ParameterizedTest
    @CsvSource({
        "-0.01,0,0,1,saldoDisponible",
        "0,-0.01,0,1,valorEmbargos",
        "0,0,-1,1,valorMatricula",
        "1.001,0,0,1,saldoDisponible",
        "0,0,0.5,1,valorMatricula",
        "0,0,0,1.5,montoSolicitado",
        "10000000000000,0,0,1,saldoDisponible",
        "0,0,0,1E+1000000000,montoSolicitado"
    })
    @DisplayName("Rechaza valores fuera del modelo de datos sin revelar el valor")
    void valoresFueraDeRango(String saldo, String embargos, String matricula, String monto, String campo) {
        assertThatThrownBy(() -> solicitud(saldo, embargos, matricula, monto))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith(campo);
    }

    @Test
    @DisplayName("Rechaza un exponente negativo enorme sin gastar CPU ni memoria")
    void exponenteNegativoEnorme() {
        assertTimeoutPreemptively(Duration.ofMillis(500), () ->
                assertThatThrownBy(() -> solicitud("1E-20000000", "0", "0", "1"))
                        .isInstanceOf(IllegalArgumentException.class)
                        .hasMessageStartingWith("saldoDisponible"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "VI ", "VIVIENDA"})
    @DisplayName("Rechaza un motivo que no tenga 1 o 2 caracteres")
    void motivoConLongitudInvalida(String motivo) {
        LocalDate fecha = LocalDate.parse("2025-01-02");
        BigDecimal uno = BigDecimal.ONE;

        assertThatThrownBy(() -> new SolicitudRetiro(fecha, motivo, fecha, uno, uno, uno, uno))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageStartingWith("motivo");
    }

    @Test
    @DisplayName("Acepta los límites del modelo y normaliza la escala")
    void limitesValidos() {
        SolicitudRetiro solicitud = solicitud("9999999999999.99", "0", "9999999999999", "-9999999999999.00");

        assertThat(solicitud.valorEmbargos()).isEqualTo(new BigDecimal("0.00"));
        assertThat(solicitud.montoSolicitado()).isEqualTo(new BigDecimal("-9999999999999"));
    }

    @Test
    @DisplayName("Exige los campos obligatorios")
    void camposObligatorios() {
        LocalDate fecha = LocalDate.parse("2025-01-02");
        BigDecimal uno = BigDecimal.ONE;

        assertThatThrownBy(() -> new SolicitudRetiro(null, "VI", fecha, uno, uno, uno, uno))
                .isInstanceOf(NullPointerException.class).hasMessageContaining("fechaRadicacion");
        assertThatThrownBy(() -> new SolicitudRetiro(fecha, "VI", fecha, uno, uno, uno, null))
                .isInstanceOf(NullPointerException.class).hasMessageContaining("montoSolicitado");
    }

    private static SolicitudRetiro solicitud(String saldo, String embargos, String matricula, String monto) {
        LocalDate fecha = LocalDate.parse("2025-01-02");
        return new SolicitudRetiro(fecha, "VI", fecha, new BigDecimal(saldo), new BigDecimal(embargos),
                new BigDecimal(matricula), new BigDecimal(monto));
    }
}
