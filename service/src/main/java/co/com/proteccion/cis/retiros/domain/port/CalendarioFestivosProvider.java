package co.com.proteccion.cis.retiros.domain.port;

import co.com.proteccion.cis.retiros.domain.model.CalendarioFestivos;

/** Entrega el calendario de festivos vigente. */
public interface CalendarioFestivosProvider {

    CalendarioFestivos obtener();
}
