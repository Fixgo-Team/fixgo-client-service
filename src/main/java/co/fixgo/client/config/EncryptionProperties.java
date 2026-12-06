package co.fixgo.client.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** AES-256 key (Base64, 32 bytes) used to encrypt phone and address at rest (RNF-17). */
@ConfigurationProperties(prefix = "fixgo.encryption")
public record EncryptionProperties(String key) {

    /** The key is a secret: never print it. */
    @Override
    public String toString() {
        return "EncryptionProperties[key=***]";
    }
}
