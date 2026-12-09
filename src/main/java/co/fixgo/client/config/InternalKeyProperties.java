package co.fixgo.client.config;

import jakarta.validation.constraints.NotBlank;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Shared key for service-to-service calls to {@code /internal/**} (header X-Internal-Key). It comes only
 * from the environment (INTERNAL_API_KEY), is required (the service does not start without it), is compared
 * in constant time and never shows in logs or toString().
 */
@Validated
@ConfigurationProperties(prefix = "fixgo.internal")
public record InternalKeyProperties(@NotBlank String key) {

    public static final String HEADER = "X-Internal-Key";

    /** Constant-time comparison of a received key with the configured one. */
    public boolean matches(String candidate) {
        if (candidate == null) {
            return false;
        }
        return MessageDigest.isEqual(key.getBytes(StandardCharsets.UTF_8), candidate.getBytes(StandardCharsets.UTF_8));
    }

    @Override
    public String toString() {
        return "InternalKeyProperties[key=***]";
    }
}
