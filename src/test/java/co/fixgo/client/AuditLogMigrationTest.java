package co.fixgo.client;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/** Not transactional on purpose: audit rows cannot be rolled back by deleting them. */
@SpringBootTest
class AuditLogMigrationTest {

    @Autowired
    private JdbcTemplate jdbc;

    @Test
    void auditLogAcceptsInsertsButRejectsUpdateAndDelete() {
        String action = "TEST_" + UUID.randomUUID().toString().substring(0, 8);
        jdbc.update("INSERT INTO audit_log (user_id, action, module, result, ip) VALUES (NULL, ?, 'client', 'OK', '127.0.0.1')", action);

        assertThatThrownBy(() -> jdbc.update("UPDATE audit_log SET result = 'FAIL' WHERE action = ?", action))
            .hasMessageContaining("insert-only");
        assertThatThrownBy(() -> jdbc.update("DELETE FROM audit_log WHERE action = ?", action))
            .hasMessageContaining("insert-only");
    }
}
