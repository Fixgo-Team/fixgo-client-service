package co.fixgo.client.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProfileRequest(
    @NotBlank @Size(max = ClientLimits.FULL_NAME) String fullName,
    @NotBlank @Size(max = ClientLimits.PHONE) String phone) {

    /** phone is sensitive: excluded on purpose. */
    @Override
    public String toString() {
        return "UpdateProfileRequest[fullName=" + fullName + "]";
    }
}
