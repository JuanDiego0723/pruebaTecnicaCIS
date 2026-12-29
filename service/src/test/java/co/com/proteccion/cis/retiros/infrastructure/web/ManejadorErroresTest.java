package co.com.proteccion.cis.retiros.infrastructure.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.com.proteccion.cis.retiros.application.query.ConsultarSimulacionHandler;
import java.sql.SQLException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

@ExtendWith(OutputCaptureExtension.class)
class ManejadorErroresTest {

    @Test
    @DisplayName("Un error de base de datos no expone montos ni SQL en la respuesta ni en los logs")
    void errorInesperadoSinDetalles(CapturedOutput salida) throws Exception {
        ConsultarSimulacionHandler falla = new ConsultarSimulacionHandler(id -> {
            throw new DataIntegrityViolationException("INSERT INTO simulacion",
                    new SQLException("Failing row contains (VI, 150847591.79)", "23514"));
        });
        MockMvc mvc = MockMvcBuilders.standaloneSetup(new SimulacionQueryController(falla))
                .setControllerAdvice(new ManejadorErrores())
                .build();

        String cuerpo = mvc.perform(get(SimulacionCommandController.RUTA + "/00000000-0000-4000-8000-000000000000"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.incidente").exists())
                .andReturn().getResponse().getContentAsString();

        assertThat(cuerpo).doesNotContain("INSERT", "150847591.79", "Exception");
        assertThat(salida.getAll())
                .contains("Error inesperado", "java.sql.SQLException", "sqlState=23514")
                .doesNotContain("INSERT INTO", "150847591.79");
    }
}
