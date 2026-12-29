package co.com.proteccion.cis.retiros.application.query;

import java.util.UUID;

/** Pide una simulación por su identificador. */
public record ConsultarSimulacionQuery(UUID id) {
}
