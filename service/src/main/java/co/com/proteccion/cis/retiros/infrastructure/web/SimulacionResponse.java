package co.com.proteccion.cis.retiros.infrastructure.web;

import co.com.proteccion.cis.retiros.domain.model.ResultadoSimulacion;
import co.com.proteccion.cis.retiros.domain.model.Simulacion;
import co.com.proteccion.cis.retiros.domain.model.SolicitudRetiro;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

/** Respuesta del GET: datos de entrada y resultado. */
record SimulacionResponse(
        UUID id,
        LocalDate fechaRadicacion,
        String motivo,
        LocalDate fechaAfiliacion,
        BigDecimal saldoDisponible,
        BigDecimal valorEmbargos,
        BigDecimal valorMatricula,
        BigDecimal montoSolicitado,
        String codigoResultado,
        BigDecimal montoAprobado,
        LocalDate fechaValoracion) {

    static SimulacionResponse de(Simulacion simulacion) {
        SolicitudRetiro solicitud = simulacion.solicitud();
        ResultadoSimulacion resultado = simulacion.resultado();
        return new SimulacionResponse(simulacion.id(), solicitud.fechaRadicacion(), solicitud.motivo(),
                solicitud.fechaAfiliacion(), solicitud.saldoDisponible(), solicitud.valorEmbargos(),
                solicitud.valorMatricula(), solicitud.montoSolicitado(), resultado.codigo().name(),
                resultado.montoAprobado(), resultado.fechaValoracion());
    }
}
