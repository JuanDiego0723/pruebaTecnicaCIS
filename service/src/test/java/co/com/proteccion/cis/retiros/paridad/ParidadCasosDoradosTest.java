package co.com.proteccion.cis.retiros.paridad;

import static org.assertj.core.api.Assertions.assertThat;

import co.com.proteccion.cis.retiros.domain.model.CalendarioFestivos;
import co.com.proteccion.cis.retiros.domain.model.ResultadoSimulacion;
import co.com.proteccion.cis.retiros.domain.model.SimuladorRetiro;
import co.com.proteccion.cis.retiros.domain.model.SolicitudRetiro;
import co.com.proteccion.cis.retiros.infrastructure.calendar.CsvCalendarioFestivosProvider;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Paridad controlada: cada caso dorado debe dar el resultado del legado o, si está declarado en
 * diferencias-esperadas.csv, el resultado nuevo aprobado en la sección 7 de spec/spec.md.
 */
class ParidadCasosDoradosTest {

    private static final Path DORADOS = Path.of("../golden/casos.csv");
    private static final Path DIFERENCIAS = Path.of("src/test/resources/paridad/diferencias-esperadas.csv");
    private static final Path RESULTADOS = Path.of("target/paridad/resultados.csv");

    private final SimuladorRetiro simulador = new SimuladorRetiro();
    private final CalendarioFestivos calendario = new CsvCalendarioFestivosProvider().obtener();

    @Test
    @DisplayName("Los 200 casos dorados coinciden o tienen una diferencia declarada")
    void paridadControlada() throws IOException {
        Files.deleteIfExists(RESULTADOS);
        Map<String, String> legado = new LinkedHashMap<>();
        Map<String, String> obtenido = new LinkedHashMap<>();
        for (String[] caso : leer(DORADOS, 11)) {
            legado.put(caso[0], String.join(",", caso[8], caso[9], caso[10]));
            obtenido.put(caso[0], simular(caso));
        }
        escribir(obtenido);

        Map<String, String> declaradas = new LinkedHashMap<>();
        for (String[] fila : leer(DIFERENCIAS, 5)) {
            declaradas.put(fila[0], String.join(",", fila[2], fila[3], fila[4]));
        }
        assertThat(legado).hasSize(200);
        assertThat(declaradas).hasSize(33);
        assertThat(legado.keySet()).containsAll(declaradas.keySet());
        declaradas.forEach((caso, nuevo) -> assertThat(nuevo)
                .as("%s está declarado como diferencia", caso).isNotEqualTo(legado.get(caso)));

        Map<String, String> esperado = new LinkedHashMap<>(legado);
        esperado.putAll(declaradas);
        assertThat(obtenido).containsExactlyEntriesOf(esperado);
    }

    private String simular(String[] caso) {
        ResultadoSimulacion resultado = simulador.simular(new SolicitudRetiro(
                LocalDate.parse(caso[1]), caso[2], LocalDate.parse(caso[3]), new BigDecimal(caso[4]),
                new BigDecimal(caso[5]), new BigDecimal(caso[6]), new BigDecimal(caso[7])), calendario);
        String fecha = resultado.fechaValoracion() == null ? "" : resultado.fechaValoracion().toString();
        return String.join(",", resultado.codigo().name(), resultado.montoAprobado().toPlainString(), fecha);
    }

    private static List<String[]> leer(Path archivo, int columnas) throws IOException {
        List<String[]> filas = new ArrayList<>();
        for (String linea : Files.readAllLines(archivo).stream().skip(1).toList()) {
            String[] campos = linea.split(",", -1);
            assertThat(campos).as("%s: %s", archivo, linea).hasSize(columnas);
            filas.add(campos);
        }
        return filas;
    }

    private static void escribir(Map<String, String> resultados) throws IOException {
        List<String> lineas = new ArrayList<>(List.of("caso_id,codigo,monto_aprobado,fecha_valoracion"));
        resultados.forEach((caso, resultado) -> lineas.add(caso + "," + resultado));
        Files.createDirectories(RESULTADOS.getParent());
        Files.write(RESULTADOS, lineas);
    }
}
