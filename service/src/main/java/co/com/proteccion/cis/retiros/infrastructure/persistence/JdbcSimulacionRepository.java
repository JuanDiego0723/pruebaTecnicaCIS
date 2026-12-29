package co.com.proteccion.cis.retiros.infrastructure.persistence;

import co.com.proteccion.cis.retiros.domain.model.CodigoResultado;
import co.com.proteccion.cis.retiros.domain.model.ResultadoSimulacion;
import co.com.proteccion.cis.retiros.domain.model.Simulacion;
import co.com.proteccion.cis.retiros.domain.model.SolicitudRetiro;
import co.com.proteccion.cis.retiros.domain.port.SimulacionQueryRepository;
import co.com.proteccion.cis.retiros.domain.port.SimulacionRepository;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
public class JdbcSimulacionRepository implements SimulacionRepository, SimulacionQueryRepository {

    private static final String INSERTAR = """
            INSERT INTO simulacion (id, fecha_radicacion, motivo, fecha_afiliacion, saldo_disponible, valor_embargos,
                                    valor_matricula, monto_solicitado, codigo_resultado, monto_aprobado,
                                    fecha_valoracion)
            VALUES (:id, :fechaRadicacion, :motivo, :fechaAfiliacion, :saldoDisponible, :valorEmbargos,
                    :valorMatricula, :montoSolicitado, :codigoResultado, :montoAprobado, :fechaValoracion)
            """;
    private static final String BUSCAR = """
            SELECT id, fecha_radicacion, motivo, fecha_afiliacion, saldo_disponible, valor_embargos,
                   valor_matricula, monto_solicitado, codigo_resultado, monto_aprobado, fecha_valoracion
            FROM simulacion
            WHERE id = :id
            """;

    private final JdbcClient jdbc;

    public JdbcSimulacionRepository(JdbcClient jdbc) {
        this.jdbc = jdbc;
    }

    @Override
    public void guardar(Simulacion simulacion) {
        SolicitudRetiro solicitud = simulacion.solicitud();
        ResultadoSimulacion resultado = simulacion.resultado();
        jdbc.sql(INSERTAR)
                .param("id", simulacion.id())
                .param("fechaRadicacion", solicitud.fechaRadicacion())
                .param("motivo", solicitud.motivo())
                .param("fechaAfiliacion", solicitud.fechaAfiliacion())
                .param("saldoDisponible", solicitud.saldoDisponible())
                .param("valorEmbargos", solicitud.valorEmbargos())
                .param("valorMatricula", solicitud.valorMatricula())
                .param("montoSolicitado", solicitud.montoSolicitado())
                .param("codigoResultado", resultado.codigo().name())
                .param("montoAprobado", resultado.montoAprobado())
                .param("fechaValoracion", resultado.fechaValoracion(), Types.DATE)
                .update();
    }

    @Override
    public Optional<Simulacion> buscarPorId(UUID id) {
        return jdbc.sql(BUSCAR).param("id", id).query(JdbcSimulacionRepository::mapear).optional();
    }

    private static Simulacion mapear(ResultSet fila, int numero) throws SQLException {
        return new Simulacion(
                fila.getObject("id", UUID.class),
                new SolicitudRetiro(
                        fila.getObject("fecha_radicacion", LocalDate.class),
                        fila.getString("motivo"),
                        fila.getObject("fecha_afiliacion", LocalDate.class),
                        fila.getBigDecimal("saldo_disponible"),
                        fila.getBigDecimal("valor_embargos"),
                        fila.getBigDecimal("valor_matricula"),
                        fila.getBigDecimal("monto_solicitado")),
                new ResultadoSimulacion(
                        CodigoResultado.valueOf(fila.getString("codigo_resultado")),
                        fila.getBigDecimal("monto_aprobado"),
                        fila.getObject("fecha_valoracion", LocalDate.class)));
    }
}
