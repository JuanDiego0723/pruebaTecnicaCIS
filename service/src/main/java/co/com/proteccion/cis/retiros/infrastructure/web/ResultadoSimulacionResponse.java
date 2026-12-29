package co.com.proteccion.cis.retiros.infrastructure.web;

import co.com.proteccion.cis.retiros.domain.model.ResultadoSimulacion;
import co.com.proteccion.cis.retiros.domain.model.Simulacion;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Respuesta del POST. */
record ResultadoSimulacionResponse(
        UUID id,
        String codigoResultado,
        BigDecimal montoAprobado,
        LocalDate fechaValoracion) {

    static ResultadoSimulacionResponse de(Simulacion simulacion) {
        ResultadoSimulacion resultado = simulacion.resultado();
        return new ResultadoSimulacionResponse(simulacion.id(), resultado.codigo().name(), resultado.montoAprobado(),
                resultado.fechaValoracion());
    }
}
