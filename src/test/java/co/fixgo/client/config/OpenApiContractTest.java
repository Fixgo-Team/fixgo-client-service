package co.fixgo.client.config;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

/** OpenAPI contract checks (RNF-24). Needs MySQL running, like the other context tests. */
@SpringBootTest(properties = {"springdoc.api-docs.enabled=true", "springdoc.swagger-ui.enabled=true"})
@AutoConfigureMockMvc
class OpenApiContractTest {

    @Autowired
    MockMvc mvc;

    @Test
    void contractDeclaresSchemasAndBearerAuth() throws Exception {
        mvc.perform(get("/v3/api-docs"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.openapi").value(org.hamcrest.Matchers.startsWith("3.")))
            .andExpect(jsonPath("$.info.title").value("FixGo Client Service"))
            .andExpect(jsonPath("$.components.securitySchemes.bearerAuth.scheme").value("bearer"))
            .andExpect(jsonPath("$.components.schemas.CreateClientRequest").exists())
            .andExpect(jsonPath("$.components.schemas.ClientProfileResponse").exists())
            .andExpect(jsonPath("$.components.schemas.SavedAddressRequest").exists())
            .andExpect(jsonPath("$.components.schemas.VehicleRequest").exists())
            .andExpect(jsonPath("$.components.schemas.VehicleResponse").exists())
            .andExpect(jsonPath("$.components.schemas.ErrorResponse.properties.code").exists());
    }

    /** Structural check: required top-level fields and every $ref resolves inside the document. */
    @Test
    void contractIsStructurallyValidAndAllReferencesResolve() throws Exception {
        String json = mvc.perform(get("/v3/api-docs")).andReturn().getResponse().getContentAsString();
        JsonNode doc = JsonMapper.builder().build().readTree(json);

        assertThat(doc.path("openapi").asString()).startsWith("3.");
        assertThat(doc.path("info").path("title").asString()).isNotBlank();
        assertThat(doc.path("info").path("version").asString()).isNotBlank();
        assertThat(doc.has("paths") || doc.has("components")).isTrue();

        List<String> broken = new ArrayList<>();
        collectBrokenRefs(doc, doc, broken);
        assertThat(broken).isEmpty();
    }

    private static void collectBrokenRefs(JsonNode root, JsonNode node, List<String> broken) {
        if (node.isObject()) {
            JsonNode ref = node.get("$ref");
            if (ref != null && ref.isString()) {
                String pointer = ref.asString();
                if (!pointer.startsWith("#/") || root.at(pointer.substring(1)).isMissingNode()) {
                    broken.add(pointer);
                }
            }
            node.forEach(child -> collectBrokenRefs(root, child, broken));
        } else if (node.isArray()) {
            node.forEach(child -> collectBrokenRefs(root, child, broken));
        }
    }

    @Test
    void swaggerUiIsPublicWhenEnabled() throws Exception {
        mvc.perform(get("/swagger-ui/index.html")).andExpect(status().isOk());
    }

    @Test
    void privateRoutesStillNeedAuthentication() throws Exception {
        mvc.perform(get("/api/anything")).andExpect(status().isUnauthorized());
    }
}
