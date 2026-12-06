package co.fixgo.client.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Base64;
import org.junit.jupiter.api.Test;

class AesGcmCipherTest {

    private static final String KEY = Base64.getEncoder().encodeToString(new byte[32]);

    @Test
    void roundTripAndRandomIv() {
        AesGcmCipher c = new AesGcmCipher(KEY);
        String a = c.encrypt("3001234567");
        assertThat(a).doesNotContain("3001234567");
        assertThat(c.decrypt(a)).isEqualTo("3001234567");
        assertThat(c.encrypt("3001234567")).isNotEqualTo(a);
    }

    @Test
    void rejectsBadKeys() {
        assertThatThrownBy(() -> new AesGcmCipher(null)).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new AesGcmCipher("%%%")).isInstanceOf(IllegalStateException.class);
        assertThatThrownBy(() -> new AesGcmCipher(Base64.getEncoder().encodeToString(new byte[16])))
            .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void tamperedOrForeignDataFailsWithoutLeakingPayload() {
        AesGcmCipher c = new AesGcmCipher(KEY);
        String enc = c.encrypt("secret");
        byte[] raw = Base64.getDecoder().decode(enc);
        raw[raw.length - 1] ^= 1;
        String tampered = Base64.getEncoder().encodeToString(raw);
        assertThatThrownBy(() -> c.decrypt(tampered)).isInstanceOf(IllegalStateException.class)
            .hasMessageNotContaining("secret");
        assertThatThrownBy(() -> c.decrypt("not base64 !!")).isInstanceOf(IllegalStateException.class);
    }

    @Test
    void converterHandlesNull() {
        EncryptedStringConverter conv = new EncryptedStringConverter(
            new co.fixgo.client.config.EncryptionProperties(KEY));
        assertThat(conv.convertToDatabaseColumn(null)).isNull();
        assertThat(conv.convertToEntityAttribute(null)).isNull();
        assertThat(conv.convertToEntityAttribute(conv.convertToDatabaseColumn("x"))).isEqualTo("x");
    }
}
