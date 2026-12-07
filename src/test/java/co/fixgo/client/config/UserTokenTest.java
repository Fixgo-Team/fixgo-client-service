package co.fixgo.client.config;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Instant;
import java.util.Date;
import java.util.List;
import java.util.stream.Stream;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;

/** RNF-15: private endpoints reject a missing, expired or otherwise invalid token. Needs MySQL. */
@SpringBootTest
@AutoConfigureMockMvc
class UserTokenTest {

    private static final TestTokenIssuer ISSUER = new TestTokenIssuer();
    /** No such endpoint: a 404 proves that authentication let the request through. */
    private static final String PRIVATE_PATH = "/clients/anything";

    @Autowired
    MockMvc mvc;

    @DynamicPropertySource
    static void firebase(DynamicPropertyRegistry registry) {
        registry.add("fixgo.firebase.project-id", () -> TestTokenIssuer.PROJECT);
        registry.add("fixgo.firebase.jwk-set-uri", ISSUER::jwkSetUri);
    }

    @AfterAll
    static void stopIssuer() {
        ISSUER.close();
    }

    @Test
    void aValidTokenIsAccepted() throws Exception {
        mvc.perform(get(PRIVATE_PATH).header(HttpHeaders.AUTHORIZATION, "Bearer " + ISSUER.token()))
            .andExpect(status().isNotFound());
    }

    @Test
    void aMissingTokenIsRejected() throws Exception {
        mvc.perform(get(PRIVATE_PATH))
            .andExpect(status().isUnauthorized())
            .andExpect(header().string(HttpHeaders.WWW_AUTHENTICATE, "Bearer"))
            .andExpect(jsonPath("$.code").value("INVALID_TOKEN"))
            .andExpect(jsonPath("$.path").value(PRIVATE_PATH));
    }

    static Stream<Arguments> invalidTokens() {
        Date past = Date.from(Instant.now().minusSeconds(600));
        return Stream.of(
            Arguments.of("expired", ISSUER.token(c -> c.expirationTime(past))),
            Arguments.of("without expiry", ISSUER.token(c -> c.expirationTime(null))),
            Arguments.of("other issuer", ISSUER.token(c -> c.issuer("https://securetoken.google.com/other"))),
            Arguments.of("other audience", ISSUER.token(c -> c.audience("other"))),
            Arguments.of("without audience", ISSUER.token(c -> c.audience(List.of()))),
            Arguments.of("without subject", ISSUER.token(c -> c.subject(null))),
            Arguments.of("forged signature", ISSUER.forgedToken()),
            Arguments.of("unsigned", TestTokenIssuer.unsignedToken()),
            Arguments.of("not a token", "abc"));
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("invalidTokens")
    void anInvalidTokenIsRejected(String reason, String token) throws Exception {
        mvc.perform(get(PRIVATE_PATH).header(HttpHeaders.AUTHORIZATION, "Bearer " + token))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("INVALID_TOKEN"))
            .andExpect(content().string(not(containsString(token))));
    }

    @Test
    void basicAuthenticationIsNotAccepted() throws Exception {
        mvc.perform(get(PRIVATE_PATH).header(HttpHeaders.AUTHORIZATION, "Basic dXNlcjpwYXNz"))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("INVALID_TOKEN"));
    }

    @Test
    void aUserTokenDoesNotOpenInternalPaths() throws Exception {
        mvc.perform(get("/internal/anything").header(HttpHeaders.AUTHORIZATION, "Bearer " + ISSUER.token()))
            .andExpect(status().isUnauthorized())
            .andExpect(jsonPath("$.code").value("INVALID_INTERNAL_KEY"));
    }
}
