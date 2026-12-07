package io.github.ivanarroyo28.ojoallink.analysis;

import io.github.ivanarroyo28.ojoallink.analysis.rule.HttpsRule;
import io.github.ivanarroyo28.ojoallink.analysis.rule.IpAddressRule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class AnalyzeControllerTest {

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        UrlAnalyzer analyzer = new UrlAnalyzer(List.of(new HttpsRule(), new IpAddressRule()));
        mockMvc = MockMvcBuilders.standaloneSetup(new AnalyzeController(analyzer)).build();
    }

    @Test
    void dangerousLinkReturnsVerdictAndReasons() throws Exception {
        mockMvc.perform(post("/api/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"http://192.168.0.5/login\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.verdict").value("DANGEROUS"))
                .andExpect(jsonPath("$.score").value(60))
                .andExpect(jsonPath("$.reasons", hasSize(2)));
    }

    @Test
    void emptyUrlReturns400() throws Exception {
        mockMvc.perform(post("/api/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void textThatIsNotALinkReturns400() throws Exception {
        mockMvc.perform(post("/api/analyze")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"esto no es un link\"}"))
                .andExpect(status().isBadRequest());
    }
}
