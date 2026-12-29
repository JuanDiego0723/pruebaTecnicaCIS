package co.com.proteccion.cis.retiros.domain.model;

import java.util.UUID;

/** Simulación evaluada, aprobada o rechazada, con su entrada y su resultado. */
public record Simulacion(UUID id, SolicitudRetiro solicitud, ResultadoSimulacion resultado) {
}
