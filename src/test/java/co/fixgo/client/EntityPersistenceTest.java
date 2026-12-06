package co.fixgo.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.fixgo.client.model.ClientProfile;
import co.fixgo.client.model.SavedAddress;
import co.fixgo.client.model.Vehicle;
import co.fixgo.client.repository.ClientProfileRepository;
import co.fixgo.client.repository.SavedAddressRepository;
import co.fixgo.client.repository.VehicleRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Entities against the real MySQL (docker compose up -d). Each test rolls back. */
@SpringBootTest
@Transactional
class EntityPersistenceTest {

    @Autowired ClientProfileRepository profiles;
    @Autowired SavedAddressRepository addresses;
    @Autowired VehicleRepository vehicles;
    @Autowired JdbcTemplate jdbc;

    private ClientProfile newProfile() {
        long account = Math.abs(UUID.randomUUID().getMostSignificantBits() % 1_000_000_000L);
        return profiles.saveAndFlush(new ClientProfile(account, "Ana Perez", "3001234567"));
    }

    @Test
    void phoneAndAddressAreEncryptedAtRestAndReadBackInClear() {
        ClientProfile p = newProfile();
        SavedAddress a = addresses.saveAndFlush(new SavedAddress(p, 1L, "Neiva", "Centro", "Calle 1 # 2-3", null));

        String rawPhone = jdbc.queryForObject("SELECT phone FROM client_profiles WHERE id = ?", String.class, p.getId());
        String rawAddr = jdbc.queryForObject("SELECT address FROM saved_addresses WHERE id = ?", String.class, a.getId());
        assertThat(rawPhone).doesNotContain("3001234567");
        assertThat(rawAddr).doesNotContain("Calle");

        assertThat(profiles.findByAccountId(p.getAccountId())).get()
            .extracting(ClientProfile::getPhone).isEqualTo("3001234567");
        assertThat(addresses.findByIdAndClientId(a.getId(), p.getId())).get()
            .extracting(SavedAddress::getAddress).isEqualTo("Calle 1 # 2-3");
        assertThat(profiles.existsByAccountId(p.getAccountId())).isTrue();
        assertThat(addresses.findByClientIdAndActiveTrue(p.getId())).hasSize(1);
    }

    @Test
    void plateIsUniquePerAccountAfterNormalizationButRepeatableAcrossAccounts() {
        ClientProfile p1 = newProfile();
        ClientProfile p2 = newProfile();
        vehicles.saveAndFlush(new Vehicle(p1, "abc 123", "Mazda", "CAR"));
        vehicles.saveAndFlush(new Vehicle(p2, "ABC123", "Kia", "CAR"));

        assertThat(vehicles.existsByClientIdAndPlate(p1.getId(), Vehicle.normalizePlate("Abc 123"))).isTrue();
        assertThat(vehicles.findByClientIdAndActiveTrue(p1.getId())).hasSize(1);
        assertThatThrownBy(() -> vehicles.saveAndFlush(new Vehicle(p1, " aBc123 ", "Mazda", "CAR")))
            .isInstanceOf(DataIntegrityViolationException.class);
    }
}
