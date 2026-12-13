package io.github.ivanarroyo28.ojoallink.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Antes de un POST desde otra dirección, el navegador pregunta con OPTIONS si puede.
 * Estas pruebas imitan esa pregunta.
 */
@SpringBootTest(properties = "ojoallink.cors.allowed-origins=https://ojo-al-link.example")
@AutoConfigureMockMvc
class CorsConfigTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void allowedWebCanCallTheApi() throws Exception {
        mvc.perform(options("/api/analyze")
                        .header("Origin", "https://ojo-al-link.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://ojo-al-link.example"));
    }

    @Test
    void otherPagesAreRejected() throws Exception {
        mvc.perform(options("/api/analyze")
                        .header("Origin", "https://pagina-falsa.example")
                        .header("Access-Control-Request-Method", "POST"))
                .andExpect(status().isForbidden());
    }
}
