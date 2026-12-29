package co.com.proteccion.cis.retiros.infrastructure.calendar;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ClassPathResource;

class CsvCalendarioFestivosProviderTest {

    @Test
    @DisplayName("Carga los festivos del recurso empaquetado")
    void cargaFestivos() {
        LocalDate valoracion = new CsvCalendarioFestivosProvider().obtener()
                .siguienteDiaHabil(LocalDate.parse("2025-06-27"));

        assertThat(valoracion).isEqualTo("2025-07-01");
    }

    @Test
    @DisplayName("El recurso empaquetado es igual al calendario de referencia de docs/")
    void igualAlCalendarioDeReferencia() throws IOException {
        String empaquetado = new ClassPathResource(CsvCalendarioFestivosProvider.RECURSO)
                .getContentAsString(StandardCharsets.UTF_8);

        assertThat(empaquetado.lines())
                .containsExactlyElementsOf(Files.readAllLines(Path.of("../docs/festivos-colombia-2025-2027.csv")));
    }
}
