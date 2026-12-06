package co.fixgo.client.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.fixgo.client.config.InternalKeyProperties;
import co.fixgo.client.model.AuditLog;
import co.fixgo.client.model.Vehicle;
import co.fixgo.client.repository.AuditLogRepository;
import co.fixgo.client.repository.ClientProfileRepository;
import co.fixgo.client.repository.VehicleRepository;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;

/**
 * POST /internal/clients against the real MySQL. Not transactional on purpose (the audit is insert-only
 * and the service commits), so each test uses its own random account id and cleans up its profile.
 */
@SpringBootTest
@AutoConfigureMockMvc
class InternalClientControllerTest {

    private static final String KEY = "test-internal-key"; // src/test/resources/application.properties

    @Autowired MockMvc mvc;
    @Autowired ClientProfileRepository profiles;
    @Autowired AuditLogRepository audit;
    @Autowired VehicleRepository vehicles;
    @Autowired JdbcTemplate jdbc;

    private static long newAccountId() {
        return Math.abs(UUID.randomUUID().getMostSignificantBits() % 1_000_000_000L) + 1_000_000_000L;
    }

    private static String body(long accountId, String name, String phone) {
        return "{\"accountId\":" + accountId + ",\"fullName\":\"" + name + "\",\"phone\":\"" + phone + "\"}";
    }

    private void cleanUp(long accountId) {
        jdbc.update("DELETE FROM vehicles WHERE client_id IN (SELECT id FROM client_profiles WHERE account_id = ?)", accountId);
        jdbc.update("DELETE FROM client_profiles WHERE account_id = ?", accountId);
    }

    @Test
    void createsTheProfileEncryptsThePhoneAndAudits() throws Exception {
        long account = newAccountId();
        try {
            mvc.perform(post("/internal/clients").header(InternalKeyProperties.HEADER, KEY)
                    .contentType(MediaType.APPLICATION_JSON).content(body(account, "Ana Perez", "3001234567")))
                .andExpect(status().isCreated())
                .andExpect(content().string(""));

            assertThat(profiles.findByAccountId(account)).get()
                .satisfies(p -> {
                    assertThat(p.getFullName()).isEqualTo("Ana Perez");
                    assertThat(p.getPhone()).isEqualTo("3001234567");
                    assertThat(p.isActive()).isTrue();
                });
            assertThat(jdbc.queryForObject("SELECT phone FROM client_profiles WHERE account_id = ?",
                String.class, account)).doesNotContain("3001234567");
            assertThat(audit.findByModuleAndAction("client", "CLIENT_PROFILE_CREATE"))
                .anyMatch(a -> account == a.getUserId() && AuditLog.SUCCESS.equals(a.getResult()));
        } finally {
            cleanUp(account);
        }
    }

    @Test
    void aSecondCallForTheSameAccountIsA409AndIsAudited() throws Exception {
        long account = newAccountId();
        try {
            String json = body(account, "Ana Perez", "3001234567");
            mvc.perform(post("/internal/clients").header(InternalKeyProperties.HEADER, KEY)
                .contentType(MediaType.APPLICATION_JSON).content(json)).andExpect(status().isCreated());

            mvc.perform(post("/internal/clients").header(InternalKeyProperties.HEADER, KEY)
                    .contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CLIENT_PROFILE_ALREADY_EXISTS"))
                .andExpect(content().string(org.hamcrest.Matchers.not(org.hamcrest.Matchers.containsString("3001234567"))));

            assertThat(audit.findByModuleAndAction("client", "CLIENT_PROFILE_CREATE"))
                .anyMatch(a -> account == a.getUserId() && AuditLog.FAILURE.equals(a.getResult()));
        } finally {
            cleanUp(account);
        }
    }

    @Test
    void invalidBodyIsA400() throws Exception {
        mvc.perform(post("/internal/clients").header(InternalKeyProperties.HEADER, KEY)
                .contentType(MediaType.APPLICATION_JSON).content("{\"accountId\":null,\"fullName\":\" \",\"phone\":\"\"}"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void withoutTheKeyNothingIsCreated() throws Exception {
        long account = newAccountId();
        mvc.perform(post("/internal/clients").contentType(MediaType.APPLICATION_JSON)
                .content(body(account, "Ana Perez", "3001234567")))
            .andExpect(status().isUnauthorized());

        assertThat(profiles.existsByAccountId(account)).isFalse();
    }

    private void createProfile(long account) throws Exception {
        mvc.perform(post("/internal/clients").header(InternalKeyProperties.HEADER, KEY)
            .contentType(MediaType.APPLICATION_JSON).content(body(account, "Ana Perez", "3001234567")))
            .andExpect(status().isCreated());
    }

    @Test
    void deletesAJustCreatedProfileAndAudits() throws Exception {
        long account = newAccountId();
        try {
            createProfile(account);

            mvc.perform(delete("/internal/clients/{id}", account).header(InternalKeyProperties.HEADER, KEY))
                .andExpect(status().isNoContent());

            assertThat(profiles.existsByAccountId(account)).isFalse();
            assertThat(audit.findByModuleAndAction("client", "CLIENT_PROFILE_DELETE"))
                .anyMatch(a -> account == a.getUserId() && AuditLog.SUCCESS.equals(a.getResult()));
        } finally {
            cleanUp(account);
        }
    }

    @Test
    void deletingAnUnknownAccountIsA404() throws Exception {
        mvc.perform(delete("/internal/clients/{id}", newAccountId()).header(InternalKeyProperties.HEADER, KEY))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.code").value("CLIENT_PROFILE_NOT_FOUND"));
    }

    @Test
    void aProfileWithVehiclesIsNotDeleted() throws Exception {
        long account = newAccountId();
        try {
            createProfile(account);
            vehicles.saveAndFlush(new Vehicle(profiles.findByAccountId(account).orElseThrow(), "ABC123", "Mazda", "CAR"));

            mvc.perform(delete("/internal/clients/{id}", account).header(InternalKeyProperties.HEADER, KEY))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("CLIENT_PROFILE_HAS_DEPENDENTS"));

            assertThat(profiles.existsByAccountId(account)).isTrue();
            assertThat(audit.findByModuleAndAction("client", "CLIENT_PROFILE_DELETE"))
                .anyMatch(a -> account == a.getUserId() && AuditLog.FAILURE.equals(a.getResult()));
        } finally {
            cleanUp(account);
        }
    }

    @Test
    void deleteWithoutTheKeyIsA401AndKeepsTheProfile() throws Exception {
        long account = newAccountId();
        try {
            createProfile(account);

            mvc.perform(delete("/internal/clients/{id}", account)).andExpect(status().isUnauthorized());

            assertThat(profiles.existsByAccountId(account)).isTrue();
        } finally {
            cleanUp(account);
        }
    }

    @Test
    void aNonNumericAccountIdIsA400() throws Exception {
        mvc.perform(delete("/internal/clients/abc").header(InternalKeyProperties.HEADER, KEY))
            .andExpect(status().isBadRequest());
    }
}
