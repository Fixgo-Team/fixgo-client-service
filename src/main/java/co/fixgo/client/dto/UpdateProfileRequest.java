package co.fixgo.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Updates the own profile")
public record UpdateProfileRequest(
    @Schema(example = "Ana Perez")     @NotBlank @Size(max = ClientLimits.FULL_NAME) String fullName,
    @Schema(description = "Phone (stored encrypted)", example = "3000000000")     @NotBlank @Size(max = ClientLimits.PHONE) String phone) {

    /** phone is sensitive: excluded on purpose. */
    @Override
    public String toString() {
        return "UpdateProfileRequest[fullName=" + fullName + "]";
    }
}
