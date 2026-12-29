package co.com.proteccion.cis.retiros.infrastructure.config;

import co.com.proteccion.cis.retiros.application.command.SimularRetiroHandler;
import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionHandler;
import co.com.proteccion.cis.retiros.domain.model.SimuladorRetiro;
import co.com.proteccion.cis.retiros.domain.port.CalendarioFestivosProvider;
import co.com.proteccion.cis.retiros.domain.port.SimulacionQueryRepository;
import co.com.proteccion.cis.retiros.domain.port.SimulacionRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AplicacionConfig {

    @Bean
    SimularRetiroHandler simularRetiroHandler(CalendarioFestivosProvider calendario, SimulacionRepository repositorio) {
        return new SimularRetiroHandler(new SimuladorRetiro(), calendario, repositorio);
    }

    @Bean
    ConsultarSimulacionHandler consultarSimulacionHandler(SimulacionQueryRepository repositorio) {
        return new ConsultarSimulacionHandler(repositorio);
    }
}
