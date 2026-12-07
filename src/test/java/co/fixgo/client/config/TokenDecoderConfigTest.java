package co.fixgo.client.config;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.JwtDecoder;

class TokenDecoderConfigTest {

    @Test
    void withoutAProjectIdEveryTokenIsRejected() {
        JwtDecoder decoder = new TokenDecoderConfig()
            .jwtDecoder(new FirebaseProperties(" ", "http://127.0.0.1:1/keys"));

        try (TestTokenIssuer issuer = new TestTokenIssuer()) {
            String token = issuer.token();
            assertThatThrownBy(() -> decoder.decode(token)).isInstanceOf(BadJwtException.class);
        }
    }
}
