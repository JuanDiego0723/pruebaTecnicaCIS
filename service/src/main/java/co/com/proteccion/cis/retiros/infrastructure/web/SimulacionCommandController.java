package co.com.proteccion.cis.retiros.infrastructure.web;

import co.com.proteccion.cis.retiros.application.command.SimularRetiroCommand;
import co.com.proteccion.cis.retiros.application.command.SimularRetiroHandler;
import co.com.proteccion.cis.retiros.domain.model.Simulacion;
import jakarta.validation.Valid;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
class SimulacionCommandController {

    static final String RUTA = "/api/v1/retiros-parciales/simulaciones";

    private static final Logger LOG = LoggerFactory.getLogger(SimulacionCommandController.class);

    private final SimularRetiroHandler handler;

    SimulacionCommandController(SimularRetiroHandler handler) {
        this.handler = handler;
    }

    @PostMapping(RUTA)
    ResponseEntity<ResultadoSimulacionResponse> simular(@Valid @RequestBody SimularRetiroRequest request) {
        Simulacion simulacion = handler.handle(new SimularRetiroCommand(request.aDominio()));
        LOG.info("Simulación creada id={} codigo={}", simulacion.id(), simulacion.resultado().codigo());
        return ResponseEntity.created(URI.create(RUTA + "/" + simulacion.id()))
                .body(ResultadoSimulacionResponse.de(simulacion));
    }
}
