package co.com.proteccion.cis.retiros.infrastructure.calendar;

import co.com.proteccion.cis.retiros.domain.model.CalendarioFestivos;
import co.com.proteccion.cis.retiros.domain.port.CalendarioFestivosProvider;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

/** Lee los festivos una sola vez, al arrancar. Un archivo ausente o inválido impide el arranque. */
@Component
public class CsvCalendarioFestivosProvider implements CalendarioFestivosProvider {

    static final String RECURSO = "calendario/festivos-colombia.csv";

    private final CalendarioFestivos calendario = new CalendarioFestivos(leer());

    @Override
    public CalendarioFestivos obtener() {
        return calendario;
    }

    private static List<LocalDate> leer() {
        try {
            return new ClassPathResource(RECURSO).getContentAsString(StandardCharsets.UTF_8)
                    .lines()
                    .skip(1)
                    .filter(linea -> !linea.isBlank())
                    .map(linea -> LocalDate.parse(linea.split(",", 2)[0].strip()))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + RECURSO, e);
        }
    }
}
