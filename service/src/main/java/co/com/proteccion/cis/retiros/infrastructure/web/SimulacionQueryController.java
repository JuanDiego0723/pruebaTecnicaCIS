package co.com.proteccion.cis.retiros.infrastructure.web;

import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionHandler;
import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionQuery;
import co.com.proteccion.cis.retiros.domain.model.SolicitudInvalidaException;
import java.util.UUID;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SimulacionQueryController {

    private final ConsultarSimulacionHandler handler;

    SimulacionQueryController(ConsultarSimulacionHandler handler) {
        this.handler = handler;
    }

    @GetMapping(SimulacionCommandController.RUTA + "/{id}")
    SimulacionResponse consultar(@PathVariable String id) {
        return SimulacionResponse.de(handler.handle(new ConsultarSimulacionQuery(aUuid(id))));
    }

    /** UUID.fromString acepta formas abreviadas como 1-1-1-1-1; aquí se exige la forma completa. */
    private static UUID aUuid(String id) {
        try {
            UUID uuid = UUID.fromString(id);
            if (uuid.toString().equalsIgnoreCase(id)) {
                return uuid;
            }
        } catch (IllegalArgumentException e) {
            // Se informa abajo, igual que la forma abreviada.
        }
        throw new SolicitudInvalidaException("id debe ser un UUID");
    }
}
