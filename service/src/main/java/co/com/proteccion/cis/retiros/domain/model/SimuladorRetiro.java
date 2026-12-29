package co.com.proteccion.cis.retiros.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;

/** Reglas RN-01 a RN-11 de spec/spec.md. El primer rechazo termina la evaluación. */
public final class SimuladorRetiro {

    private static final String VIVIENDA = "VI";
    private static final String EDUCACION = "ED";
    private static final BigDecimal PORCENTAJE_MAXIMO = new BigDecimal("0.90");
    private static final int ANIOS_MINIMOS_VIVIENDA = 1;
    private static final int DIA_CORTE = 25;

    /**
     * @throws CalendarioNoDisponibleException si la valoración necesita un año sin festivos cargados
     */
    public ResultadoSimulacion simular(SolicitudRetiro solicitud, CalendarioFestivos calendario) {
        if (solicitud.montoSolicitado().signum() <= 0) {
            return ResultadoSimulacion.rechazado(CodigoResultado.R04);
        }
        boolean esVivienda = VIVIENDA.equals(solicitud.motivo());
        if (!esVivienda && !EDUCACION.equals(solicitud.motivo())) {
            return ResultadoSimulacion.rechazado(CodigoResultado.R01);
        }
        BigDecimal neto = solicitud.saldoDisponible().subtract(solicitud.valorEmbargos());
        if (neto.signum() <= 0) {
            return ResultadoSimulacion.rechazado(CodigoResultado.R03);
        }
        if (esVivienda && !cumpleAntiguedad(solicitud)) {
            return ResultadoSimulacion.rechazado(CodigoResultado.R02);
        }

        BigDecimal maximo = neto.multiply(PORCENTAJE_MAXIMO).setScale(0, RoundingMode.HALF_UP);
        BigDecimal tope = esVivienda ? maximo : maximo.min(solicitud.valorMatricula());
        BigDecimal aprobado = solicitud.montoSolicitado().min(tope);
        CodigoResultado codigo = aprobado.compareTo(solicitud.montoSolicitado()) == 0
                ? CodigoResultado.A00
                : CodigoResultado.A01;
        return new ResultadoSimulacion(codigo, aprobado, fechaValoracion(solicitud.fechaRadicacion(), calendario));
    }

    private static boolean cumpleAntiguedad(SolicitudRetiro solicitud) {
        LocalDate aniversario = solicitud.fechaAfiliacion().plusYears(ANIOS_MINIMOS_VIVIENDA);
        return !solicitud.fechaRadicacion().isBefore(aniversario);
    }

    private static LocalDate fechaValoracion(LocalDate radicacion, CalendarioFestivos calendario) {
        return radicacion.getDayOfMonth() > DIA_CORTE ? calendario.siguienteDiaHabil(radicacion) : radicacion;
    }
}
