package co.com.proteccion.cis.retiros.domain.port;

import co.com.proteccion.cis.retiros.domain.model.Simulacion;

/** Lado de escritura: guarda simulaciones. */
public interface SimulacionRepository {

    void guardar(Simulacion simulacion);
}
