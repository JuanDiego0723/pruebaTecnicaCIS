package co.com.proteccion.cis.retiros.infrastructure.config;

import com.fasterxml.jackson.core.StreamReadConstraints;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Límites de lectura JSON: una solicitud ocupa unos 300 bytes. */
@Configuration
public class JsonConfig {

    /** Jackson lo comprueba por bloques, así que el corte real ocurre pocos KB después. */
    private static final int LONGITUD_MAXIMA = 8_192;

    @Bean
    Jackson2ObjectMapperBuilderCustomizer limitesDeLectura() {
        return builder -> builder.postConfigurer(mapper -> mapper.getFactory().setStreamReadConstraints(
                StreamReadConstraints.builder()
                        .maxDocumentLength(LONGITUD_MAXIMA)
                        .maxStringLength(LONGITUD_MAXIMA)
                        .build()));
    }
}
