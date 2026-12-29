package co.com.proteccion.cis.retiros.domain.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Datos de entrada de una simulación. Un monto solicitado no positivo o un motivo desconocido
 * son válidos aquí: los rechaza {@link SimuladorRetiro} con su código de resultado.
 */
public record SolicitudRetiro(
        LocalDate fechaRadicacion,
        String motivo,
        LocalDate fechaAfiliacion,
        BigDecimal saldoDisponible,
        BigDecimal valorEmbargos,
        BigDecimal valorMatricula,
        BigDecimal montoSolicitado) {

    private static final int LONGITUD_MAXIMA_MOTIVO = 2;
    private static final int DIGITOS_ENTEROS = 13;
    /** Admite ceros sobrantes, pero evita que setScale opere con exponentes enormes. */
    private static final int ESCALA_MAXIMA = 15;
    private static final int CENTAVOS = 2;
    /** Rango del tipo fecha *ISO del legado. */
    private static final int ANIO_MINIMO = 1;
    private static final int ANIO_MAXIMO = 9999;
    private static final int PESOS = 0;

    public SolicitudRetiro {
        Objects.requireNonNull(fechaRadicacion, "fechaRadicacion es obligatoria");
        exigirRango(fechaRadicacion, "fechaRadicacion");
        Objects.requireNonNull(motivo, "motivo es obligatorio");
        if (motivo.isEmpty() || motivo.length() > LONGITUD_MAXIMA_MOTIVO) {
            throw new SolicitudInvalidaException("motivo debe tener 1 o " + LONGITUD_MAXIMA_MOTIVO + " caracteres");
        }
        if (motivo.chars().anyMatch(c -> Character.isISOControl(c) || Character.isSurrogate((char) c))) {
            throw new SolicitudInvalidaException("motivo contiene caracteres no permitidos");
        }
        Objects.requireNonNull(fechaAfiliacion, "fechaAfiliacion es obligatoria");
        exigirRango(fechaAfiliacion, "fechaAfiliacion");
        saldoDisponible = noNegativo(normalizar(saldoDisponible, CENTAVOS, "saldoDisponible"), "saldoDisponible");
        valorEmbargos = noNegativo(normalizar(valorEmbargos, CENTAVOS, "valorEmbargos"), "valorEmbargos");
        valorMatricula = noNegativo(normalizar(valorMatricula, PESOS, "valorMatricula"), "valorMatricula");
        montoSolicitado = normalizar(montoSolicitado, PESOS, "montoSolicitado");
    }

    private static void exigirRango(LocalDate fecha, String campo) {
        if (fecha.getYear() < ANIO_MINIMO || fecha.getYear() > ANIO_MAXIMO) {
            throw new SolicitudInvalidaException(campo + " debe estar entre los años 0001 y 9999");
        }
    }

    private static BigDecimal normalizar(BigDecimal valor, int decimales, String campo) {
        Objects.requireNonNull(valor, () -> campo + " es obligatorio");
        if ((long) valor.precision() - valor.scale() > DIGITOS_ENTEROS) {
            throw new SolicitudInvalidaException(campo + " supera " + DIGITOS_ENTEROS + " dígitos enteros");
        }
        if (valor.scale() > ESCALA_MAXIMA) {
            throw new SolicitudInvalidaException(campo + " admite máximo " + decimales + " decimales");
        }
        try {
            return valor.setScale(decimales, RoundingMode.UNNECESSARY);
        } catch (ArithmeticException e) {
            throw new SolicitudInvalidaException(campo + " admite máximo " + decimales + " decimales");
        }
    }

    private static BigDecimal noNegativo(BigDecimal valor, String campo) {
        if (valor.signum() < 0) {
            throw new SolicitudInvalidaException(campo + " no puede ser negativo");
        }
        return valor;
    }
}
