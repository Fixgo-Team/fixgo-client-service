package co.fixgo.client.config;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimNames;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.web.client.RestTemplate;

/** Validates Firebase ID tokens: RS256 signature, expiry, issuer, audience and subject (RNF-15). */
@Slf4j
@Configuration
public class TokenDecoderConfig {

    private static final String ISSUER_PREFIX = "https://securetoken.google.com/";
    /** Same limit as the calls between services (RNF-12). */
    private static final Duration KEYS_TIMEOUT = Duration.ofSeconds(2);

    @Bean
    JwtDecoder jwtDecoder(FirebaseProperties firebase) {
        if (!firebase.configured()) {
            log.warn("FIREBASE_PROJECT_ID is not set: every user token will be rejected");
            return token -> {
                throw new BadJwtException("Token validation is not configured");
            };
        }
        SimpleClientHttpRequestFactory http = new SimpleClientHttpRequestFactory();
        http.setConnectTimeout(KEYS_TIMEOUT);
        http.setReadTimeout(KEYS_TIMEOUT);
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSetUri(firebase.jwkSetUri())
            .jwsAlgorithm(SignatureAlgorithm.RS256)
            .restOperations(new RestTemplate(http))
            .build();
        decoder.setJwtValidator(validator(firebase.projectId()));
        return decoder;
    }

    private static OAuth2TokenValidator<Jwt> validator(String projectId) {
        return new DelegatingOAuth2TokenValidator<>(
            JwtValidators.createDefaultWithIssuer(ISSUER_PREFIX + projectId),
            // The default timestamp check accepts a token without expiry.
            new JwtClaimValidator<Instant>(JwtClaimNames.EXP, exp -> exp != null),
            new JwtClaimValidator<List<String>>(JwtClaimNames.AUD, aud -> aud != null && aud.contains(projectId)),
            new JwtClaimValidator<String>(JwtClaimNames.SUB, sub -> sub != null && !sub.isBlank()));
    }
}
