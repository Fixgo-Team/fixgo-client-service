package co.fixgo.client.config;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

/**
 * Firebase project that issues the user tokens. {@code projectId} is not a secret; when blank, every user
 * token is rejected.
 */
@Validated
@ConfigurationProperties(prefix = "fixgo.firebase")
public record FirebaseProperties(String projectId, @NotBlank String jwkSetUri) {

    public boolean configured() {
        return projectId != null && !projectId.isBlank();
    }
}
