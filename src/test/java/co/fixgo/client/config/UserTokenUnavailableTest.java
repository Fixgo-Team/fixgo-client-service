package co.fixgo.client.config;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.web.servlet.MockMvc;

/** When the public keys cannot be fetched the request fails in a controlled way. Needs MySQL. */
@SpringBootTest(properties = {"fixgo.firebase.project-id=" + TestTokenIssuer.PROJECT,
    "fixgo.firebase.jwk-set-uri=http://127.0.0.1:1/keys"})
@AutoConfigureMockMvc
class UserTokenUnavailableTest {

    @Autowired
    MockMvc mvc;

    @Test
    void answersServiceUnavailable() throws Exception {
        try (TestTokenIssuer issuer = new TestTokenIssuer()) {
            mvc.perform(get("/clients/anything").header(HttpHeaders.AUTHORIZATION, "Bearer " + issuer.token()))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("AUTHENTICATION_UNAVAILABLE"));
        }
    }
}
