package co.fixgo.client.model;

import static org.assertj.core.api.Assertions.assertThat;

import co.fixgo.client.config.EncryptionProperties;
import org.junit.jupiter.api.Test;

class EntityToStringTest {

    @Test
    void phoneAndAddressNeverAppearInToString() {
        ClientProfile p = new ClientProfile(1L, "Ana Perez", "3001234567");
        SavedAddress a = new SavedAddress(p, 5L, "Neiva", "Centro", "Calle 1 # 2-3", "frente al parque");
        assertThat(p.toString()).doesNotContain("3001234567");
        assertThat(a.toString()).doesNotContain("Calle 1").doesNotContain("3001234567");
        assertThat(new EncryptionProperties("k").toString()).doesNotContain("k]").contains("***");
    }

    @Test
    void plateIsNormalizedWithoutFormatValidation() {
        ClientProfile p = new ClientProfile(1L, "Ana", "3001234567");
        assertThat(new Vehicle(p, " abc 123 ", "Mazda", "CAR").getPlate()).isEqualTo("ABC123");
        assertThat(Vehicle.normalizePlate("x-1\t2")).isEqualTo("X-12"); // format is not validated
        assertThat(Vehicle.normalizePlate(null)).isNull();
        Vehicle v = new Vehicle(p, "AAA111", "Mazda", "CAR");
        v.setPlate("bbb 222");
        v.setBrand("Kia");
        v.setType("MOTO");
        v.setActive(false);
        assertThat(v.toString()).contains("BBB222");
        assertThat(v.getBrand()).isEqualTo("Kia");
    }
}
