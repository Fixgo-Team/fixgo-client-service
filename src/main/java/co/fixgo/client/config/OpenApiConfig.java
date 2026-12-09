package co.fixgo.client.config;

import co.fixgo.client.dto.ClientProfileResponse;
import co.fixgo.client.dto.CreateClientRequest;
import co.fixgo.client.dto.SavedAddressRequest;
import co.fixgo.client.dto.SavedAddressResponse;
import co.fixgo.client.dto.UpdateProfileRequest;
import co.fixgo.client.dto.VehicleRequest;
import co.fixgo.client.dto.VehicleResponse;
import co.fixgo.client.exception.ErrorResponse;
import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import java.util.List;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** OpenAPI 3 contract metadata (RNF-24). Private endpoints use a bearer token; /internal/** uses the shared service key. */
@Configuration
public class OpenApiConfig {

    static final String BEARER = "bearerAuth";
    public static final String INTERNAL_KEY = "internalKey";

    @Bean
    OpenAPI clientServiceOpenApi() {
        return new OpenAPI()
            .info(new Info()
                .title("FixGo Client Service")
                .description("Client profile, saved addresses and saved vehicles (client-service)")
                .version("0.0.1"))
            .components(new Components()
                .addSecuritySchemes(BEARER,
                    new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer").bearerFormat("JWT"))
                .addSecuritySchemes(INTERNAL_KEY,
                    new SecurityScheme().type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER)
                        .name(InternalKeyProperties.HEADER)))
            .addSecurityItem(new SecurityRequirement().addList(BEARER));
    }

    /**
     * Adds the DTOs and the error body to the contract even before endpoints reference them
     * (springdoc only lists schemas that some endpoint uses). Harmless once endpoints exist.
     */
    @Bean
    OpenApiCustomizer dtoSchemaCustomizer() {
        return openApi -> List.of(
                CreateClientRequest.class, UpdateProfileRequest.class, ClientProfileResponse.class,
                SavedAddressRequest.class, SavedAddressResponse.class, VehicleRequest.class,
                VehicleResponse.class, ErrorResponse.class)
            .forEach(type -> ModelConverters.getInstance().readAll(type)
                .forEach((name, schema) -> openApi.getComponents().addSchemas(name, schema)));
    }
}
