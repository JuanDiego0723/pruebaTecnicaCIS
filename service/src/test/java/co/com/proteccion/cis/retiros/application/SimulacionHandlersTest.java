package co.com.proteccion.cis.retiros.application;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.com.proteccion.cis.retiros.application.command.SimularRetiroCommand;
import co.com.proteccion.cis.retiros.application.command.SimularRetiroHandler;
import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionHandler;
import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionQuery;
import co.com.proteccion.cis.retiros.application.query.SimulacionNoEncontradaException;
import co.com.proteccion.cis.retiros.domain.model.CalendarioFestivos;
import co.com.proteccion.cis.retiros.domain.model.CalendarioNoDisponibleException;
import co.com.proteccion.cis.retiros.domain.model.CodigoResultado;
import co.com.proteccion.cis.retiros.domain.model.Simulacion;
import co.com.proteccion.cis.retiros.domain.model.SimuladorRetiro;
import co.com.proteccion.cis.retiros.domain.model.SolicitudRetiro;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class SimulacionHandlersTest {

    private final Map<UUID, Simulacion> guardadas = new HashMap<>();
    private final CalendarioFestivos calendario = new CalendarioFestivos(List.of(LocalDate.parse("2025-01-01")));
    private final SimularRetiroHandler comando = new SimularRetiroHandler(
            new SimuladorRetiro(), () -> calendario, s -> guardadas.put(s.id(), s));
    private final ConsultarSimulacionHandler consulta =
            new ConsultarSimulacionHandler(id -> Optional.ofNullable(guardadas.get(id)));

    @Test
    @DisplayName("Guarda la simulación aprobada y la consulta la devuelve igual")
    void guardaYConsulta() {
        Simulacion simulacion = comando.handle(new SimularRetiroCommand(solicitud("2025-09-24", "VI")));

        assertThat(simulacion.resultado().codigo()).isEqualTo(CodigoResultado.A00);
        assertThat(consulta.handle(new ConsultarSimulacionQuery(simulacion.id()))).isEqualTo(simulacion);
    }

    @Test
    @DisplayName("También guarda los rechazos")
    void guardaRechazos() {
        Simulacion simulacion = comando.handle(new SimularRetiroCommand(solicitud("2025-09-24", "CA")));

        assertThat(guardadas).containsEntry(simulacion.id(), simulacion);
        assertThat(simulacion.resultado().codigo()).isEqualTo(CodigoResultado.R01);
    }

    @Test
    @DisplayName("Cada llamada crea una simulación distinta")
    void noEsIdempotente() {
        SimularRetiroCommand mismo = new SimularRetiroCommand(solicitud("2025-09-24", "VI"));
        comando.handle(mismo);
        comando.handle(mismo);

        assertThat(guardadas).hasSize(2);
    }

    @Test
    @DisplayName("Si falta el calendario no guarda nada")
    void sinCalendarioNoGuarda() {
        SimularRetiroCommand sinFestivos = new SimularRetiroCommand(solicitud("2030-07-30", "VI"));

        assertThatThrownBy(() -> comando.handle(sinFestivos)).isInstanceOf(CalendarioNoDisponibleException.class);
        assertThat(guardadas).isEmpty();
    }

    @Test
    @DisplayName("Consultar un id inexistente falla de forma explícita")
    void inexistente() {
        ConsultarSimulacionQuery inexistente = new ConsultarSimulacionQuery(UUID.randomUUID());

        assertThatThrownBy(() -> consulta.handle(inexistente)).isInstanceOf(SimulacionNoEncontradaException.class);
    }

    private static SolicitudRetiro solicitud(String radicacion, String motivo) {
        return new SolicitudRetiro(LocalDate.parse(radicacion), motivo, LocalDate.parse("2010-01-01"),
                new BigDecimal("1000"), BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("100"));
    }
}
