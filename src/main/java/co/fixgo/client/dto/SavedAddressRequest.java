package co.fixgo.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "Saved address; the street address is stored encrypted")
public record SavedAddressRequest(
    @NotNull Long zoneId,
    @NotBlank @Size(max = ClientLimits.MUNICIPALITY) String municipality,
    @Size(max = ClientLimits.NEIGHBORHOOD) String neighborhood,
    @Schema(description = "Street address", example = "Calle 0 # 0-00")     @NotBlank @Size(max = ClientLimits.ADDRESS) String address,
    @Size(max = ClientLimits.REFERENCE_POINT) String referencePoint) {

    /** address is sensitive: excluded on purpose. */
    @Override
    public String toString() {
        return "SavedAddressRequest[zoneId=" + zoneId + ", municipality=" + municipality + "]";
    }
}
