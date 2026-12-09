package co.fixgo.client.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import co.fixgo.client.config.IntegrationRequestLogFilter;
import co.fixgo.client.config.IntegrationSecurityConfig;
import co.fixgo.client.service.CreationDelay;
import co.fixgo.client.service.impl.InjectedCreationDelay;
import co.fixgo.client.service.impl.NoCreationDelay;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

/** /test-support exists only with the "integration" profile; the normal image has no trace of it. */
class IntegrationControlControllerTest {

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    @ActiveProfiles("integration")
    class WithTheProfile {

        @Autowired MockMvc mvc;
        @Autowired CreationDelay delay;

        @Test
        void armsTheDelayWithoutCredentials() throws Exception {
            assertThat(delay).isInstanceOf(InjectedCreationDelay.class);
            mvc.perform(post("/test-support/delay-next-create/0")).andExpect(status().isNoContent());
        }

        @Test
        void rejectsOutOfRangeValues() throws Exception {
            mvc.perform(post("/test-support/delay-next-create/-1")).andExpect(status().isBadRequest());
            mvc.perform(post("/test-support/delay-next-create/30001")).andExpect(status().isBadRequest());
        }
    }

    @Nested
    @SpringBootTest
    @AutoConfigureMockMvc
    class WithoutTheProfile {

        @Autowired MockMvc mvc;
        @Autowired ApplicationContext context;
        @Autowired CreationDelay delay;

        @Test
        void noTestSupportBeanExists() {
            assertThat(delay).isInstanceOf(NoCreationDelay.class);
            assertThat(context.getBeanNamesForType(IntegrationControlController.class)).isEmpty();
            assertThat(context.getBeanNamesForType(InjectedCreationDelay.class)).isEmpty();
            assertThat(context.getBeanNamesForType(IntegrationSecurityConfig.class)).isEmpty();
            assertThat(context.getBeanNamesForType(IntegrationRequestLogFilter.class)).isEmpty();
        }

        @Test
        void theEndpointIsNotReachable() throws Exception {
            mvc.perform(post("/test-support/delay-next-create/1000")).andExpect(status().isUnauthorized());
        }
    }
}
