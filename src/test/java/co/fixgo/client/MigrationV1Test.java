package co.fixgo.client;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Verifies the V1 schema against the real MySQL (docker compose up -d). Each test rolls back. */
@SpringBootTest
@Transactional
class MigrationV1Test {

    @Autowired
    private JdbcTemplate jdbc;

    private long insertClient(long accountId) {
        jdbc.update("INSERT INTO client_profiles (account_id, full_name, phone) VALUES (?, 'Ana Perez', 'ciphertext')",
            accountId);
        return jdbc.queryForObject("SELECT id FROM client_profiles WHERE account_id = ?", Long.class, accountId);
    }

    private void insertVehicle(long clientId, String plate) {
        jdbc.update("INSERT INTO vehicles (client_id, plate, brand, type) VALUES (?, ?, 'Mazda', 'CAR')",
            clientId, plate);
    }

    private static long uniqueId() {
        return Math.abs(UUID.randomUUID().getMostSignificantBits() % 1_000_000_000L);
    }

    @Test
    void oneProfilePerAccount() {
        long account = uniqueId();
        insertClient(account);
        assertThatThrownBy(() -> insertClient(account)).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void plateCannotRepeatInOneAccountButCanAcrossAccounts() {
        long c1 = insertClient(uniqueId());
        long c2 = insertClient(uniqueId());
        insertVehicle(c1, "ABC123");
        insertVehicle(c2, "ABC123");

        assertThatThrownBy(() -> insertVehicle(c1, "ABC123")).isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void addressesAndVehiclesNeedAnExistingClient() {
        assertThatThrownBy(() -> insertVehicle(-1L, "ZZZ999")).isInstanceOf(DataIntegrityViolationException.class);
        assertThatThrownBy(() -> jdbc.update(
            "INSERT INTO saved_addresses (client_id, zone_id, municipality, address) VALUES (-1, 1, 'Neiva', 'x')"))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void clientWithAddressesCannotBePhysicallyDeleted() {
        long client = insertClient(uniqueId());
        jdbc.update("INSERT INTO saved_addresses (client_id, zone_id, municipality, address) VALUES (?, 1, 'Neiva', 'x')",
            client);

        assertThatThrownBy(() -> jdbc.update("DELETE FROM client_profiles WHERE id = ?", client))
            .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void newRowsAreActiveByDefault() {
        long client = insertClient(uniqueId());
        Boolean active = jdbc.queryForObject("SELECT active FROM client_profiles WHERE id = ?", Boolean.class, client);
        assertThat(active).isTrue();
    }
}
