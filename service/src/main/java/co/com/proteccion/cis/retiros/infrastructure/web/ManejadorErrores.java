package co.com.proteccion.cis.retiros.infrastructure.web;

import co.com.proteccion.cis.retiros.application.query.SimulacionNoEncontradaException;
import co.com.proteccion.cis.retiros.domain.model.CalendarioNoDisponibleException;
import co.com.proteccion.cis.retiros.domain.model.SolicitudInvalidaException;
import java.sql.SQLException;
import java.util.UUID;
import java.util.stream.Collectors;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

/** Convierte los errores en application/problem+json sin exponer detalles internos. */
@RestControllerAdvice
class ManejadorErrores extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler
    ProblemDetail solicitudInvalida(SolicitudInvalidaException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail calendarioNoDisponible(CalendarioNoDisponibleException e) {
        return ProblemDetail.forStatusAndDetail(HttpStatus.UNPROCESSABLE_ENTITY, e.getMessage());
    }

    @ExceptionHandler
    ProblemDetail simulacionNoEncontrada(SimulacionNoEncontradaException e) {
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        problema.setProperty("codigoResultado", SimulacionNoEncontradaException.CODIGO);
        return problema;
    }

    /**
     * El mensaje de la excepción no se registra: PostgreSQL incluye en él la fila rechazada, con los montos.
     * El identificador del incidente permite relacionar la respuesta con el log.
     */
    @ExceptionHandler
    ProblemDetail errorInesperado(Exception e) {
        UUID incidente = UUID.randomUUID();
        Throwable causa = e;
        while (causa.getCause() != null && causa.getCause() != causa) {
            causa = causa.getCause();
        }
        StackTraceElement[] traza = causa.getStackTrace();
        LOG.error("Error inesperado incidente={} tipo={} causa={} sqlState={} en={}", incidente, e.getClass().getName(),
                causa.getClass().getName(),
                causa instanceof SQLException sql ? sql.getSQLState() : "no aplica",
                traza.length == 0 ? "desconocido" : traza[0]);
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "No se pudo procesar la solicitud");
        problema.setProperty("incidente", incidente);
        return problema;
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException e,
            HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        String campos = e.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getField).distinct().sorted().collect(Collectors.joining(", "));
        ProblemDetail problema = ProblemDetail.forStatusAndDetail(status, "Campos obligatorios ausentes: " + campos);
        return handleExceptionInternal(e, problema, headers, status, request);
    }
}
