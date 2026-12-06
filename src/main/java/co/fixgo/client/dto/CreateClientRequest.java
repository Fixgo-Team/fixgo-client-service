package co.fixgo.client.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Body of POST /internal/clients (created by auth-service, V2). */
public record CreateClientRequest(
    @NotNull Long accountId,
    @NotBlank @Size(max = ClientLimits.FULL_NAME) String fullName,
    @NotBlank @Size(max = ClientLimits.PHONE) String phone) {

    /** phone is sensitive: excluded on purpose. */
    @Override
    public String toString() {
        return "CreateClientRequest[accountId=" + accountId + "]";
    }
}
