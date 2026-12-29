package co.com.proteccion.cis.retiros.application.command;

import co.com.proteccion.cis.retiros.domain.model.ResultadoSimulacion;
import co.com.proteccion.cis.retiros.domain.model.Simulacion;
import co.com.proteccion.cis.retiros.domain.model.SimuladorRetiro;
import co.com.proteccion.cis.retiros.domain.port.CalendarioFestivosProvider;
import co.com.proteccion.cis.retiros.domain.port.SimulacionRepository;
import java.util.UUID;

/** Evalúa la solicitud y guarda el resultado, también cuando es un rechazo. */
public class SimularRetiroHandler {

    private final SimuladorRetiro simulador;
    private final CalendarioFestivosProvider calendario;
    private final SimulacionRepository repositorio;

    public SimularRetiroHandler(SimuladorRetiro simulador, CalendarioFestivosProvider calendario,
            SimulacionRepository repositorio) {
        this.simulador = simulador;
        this.calendario = calendario;
        this.repositorio = repositorio;
    }

    public Simulacion handle(SimularRetiroCommand comando) {
        ResultadoSimulacion resultado = simulador.simular(comando.solicitud(), calendario.obtener());
        Simulacion simulacion = new Simulacion(UUID.randomUUID(), comando.solicitud(), resultado);
        repositorio.guardar(simulacion);
        return simulacion;
    }
}
