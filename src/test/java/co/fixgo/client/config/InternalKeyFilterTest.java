package co.fixgo.client.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

/** /internal/** requires X-Internal-Key; the rest of the API keeps its own rules. Needs MySQL. */
@SpringBootTest
@AutoConfigureMockMvc
class InternalKeyFilterTest {

    private static final String KEY = "test-internal-key"; // src/test/resources/application.properties

    @Autowired
    MockMvc mvc;

    @Test
    void missingKeyIsRejected() throws Exception {
        mvc.perform(get("/internal/anything"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("INVALID_INTERNAL_KEY"))
            .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString(KEY))));
    }

    @Test
    void wrongKeyIsRejected() throws Exception {
        mvc.perform(get("/internal/anything").header(InternalKeyProperties.HEADER, "nope"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("INVALID_INTERNAL_KEY"));
    }

    @Test
    void validKeyPassesTheFilter() throws Exception {
        // No such endpoint: reaching the 404 proves the filter and the authorization rule let it through.
        mvc.perform(get("/internal/anything").header(InternalKeyProperties.HEADER, KEY))
            .andExpect(status().isNotFound());
    }

    @Test
    void theKeyDoesNotOpenOtherPaths() throws Exception {
        mvc.perform(get("/api/anything").header(InternalKeyProperties.HEADER, KEY))
            .andExpect(status().isUnauthorized());
    }

    @Test
    void healthStaysPublic() throws Exception {
        mvc.perform(get("/actuator/health")).andExpect(status().isOk());
    }
}
