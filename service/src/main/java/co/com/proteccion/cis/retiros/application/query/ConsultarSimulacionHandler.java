package co.com.proteccion.cis.retiros.application.query;

import co.com.proteccion.cis.retiros.domain.model.Simulacion;
import co.com.proteccion.cis.retiros.domain.port.SimulacionQueryRepository;

/** Lee una simulación guardada. */
public class ConsultarSimulacionHandler {

    private final SimulacionQueryRepository repositorio;

    public ConsultarSimulacionHandler(SimulacionQueryRepository repositorio) {
        this.repositorio = repositorio;
    }

    /** @throws SimulacionNoEncontradaException si no existe */
    public Simulacion handle(ConsultarSimulacionQuery consulta) {
        return repositorio.buscarPorId(consulta.id()).orElseThrow(SimulacionNoEncontradaException::new);
    }
}
