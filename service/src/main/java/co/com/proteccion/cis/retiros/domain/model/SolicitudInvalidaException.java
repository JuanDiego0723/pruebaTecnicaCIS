package co.com.proteccion.cis.retiros.domain.model;

/** Un dato de entrada no cumple el modelo. El mensaje nombra el campo y nunca incluye su valor. */
public class SolicitudInvalidaException extends IllegalArgumentException {

    public SolicitudInvalidaException(String mensaje) {
        super(mensaje);
    }
}
