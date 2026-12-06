package co.fixgo.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body of POST /internal/clients (created by auth-service, V2). */
@Schema(description = "Creates the client profile (internal, called by auth-service)")
public record CreateClientRequest(
    @Schema(description = "Account id in auth-service", example = "42") @NotNull Long accountId,
    @Schema(description = "Full name", example = "Ana Perez") @NotBlank @Size(max = ClientLimits.FULL_NAME) String fullName,
    @Schema(description = "Phone (stored encrypted)", example = "3000000000") @NotBlank @Size(max = ClientLimits.PHONE) String phone) {

    /** phone is sensitive: excluded on purpose. */
    @Override
    public String toString() {
        return "CreateClientRequest[accountId=" + accountId + "]";
    }
}
