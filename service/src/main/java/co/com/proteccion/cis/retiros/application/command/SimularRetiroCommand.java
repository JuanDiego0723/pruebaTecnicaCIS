package co.com.proteccion.cis.retiros.application.command;

import co.com.proteccion.cis.retiros.domain.model.SolicitudRetiro;

/** Pide evaluar y guardar una simulación. */
public record SimularRetiroCommand(SolicitudRetiro solicitud) {
}
