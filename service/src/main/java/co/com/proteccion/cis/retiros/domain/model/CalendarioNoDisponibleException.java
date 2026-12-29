package co.com.proteccion.cis.retiros.domain.model;

/** Se necesita saber si un día es hábil en un año sin festivos cargados. */
public class CalendarioNoDisponibleException extends RuntimeException {

    public CalendarioNoDisponibleException(int anio) {
        super("No hay festivos cargados para el año " + anio);
    }
}
