package co.fixgo.client.controller;

import co.fixgo.client.config.OpenApiConfig;
import co.fixgo.client.dto.CreateClientRequest;
import co.fixgo.client.exception.ErrorResponse;
import co.fixgo.client.service.ClientProfileService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Service-to-service API for auth-service. Guarded by X-Internal-Key; never exposed through the gateway (IC-07). */
@RestController
@RequestMapping("/internal/clients")
@Tag(name = "Internal clients", description = "Called by auth-service only (X-Internal-Key)")
@SecurityRequirement(name = OpenApiConfig.INTERNAL_KEY)
public class InternalClientController {

    private final ClientProfileService service;

    public InternalClientController(ClientProfileService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Creates the client profile of a new account (RF1.1)")
    @ApiResponse(responseCode = "201", description = "Profile created")
    @ApiResponse(responseCode = "400", description = "Validation error",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "401", description = "Missing or wrong internal key",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "The account already has a profile",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public void create(@Valid @RequestBody CreateClientRequest request) {
        service.create(request);
    }

    @DeleteMapping("/{accountId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Removes a just-created profile (compensation of a failed registration)",
        description = "Physical delete, allowed only while the profile has no saved addresses or vehicles (RN-08).")
    @ApiResponse(responseCode = "204", description = "Profile removed")
    @ApiResponse(responseCode = "401", description = "Missing or wrong internal key",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "404", description = "The account has no profile",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    @ApiResponse(responseCode = "409", description = "The profile has saved addresses or vehicles",
        content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    public void delete(@PathVariable Long accountId) {
        service.deleteByAccountId(accountId);
    }
}
