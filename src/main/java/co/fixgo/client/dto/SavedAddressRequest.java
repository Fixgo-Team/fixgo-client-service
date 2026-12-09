package co.fixgo.client.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SavedAddressRequest(
    @NotNull Long zoneId,
    @NotBlank @Size(max = ClientLimits.MUNICIPALITY) String municipality,
    @Size(max = ClientLimits.NEIGHBORHOOD) String neighborhood,
    @NotBlank @Size(max = ClientLimits.ADDRESS) String address,
    @Size(max = ClientLimits.REFERENCE_POINT) String referencePoint) {

    /** address is sensitive: excluded on purpose. */
    @Override
    public String toString() {
        return "SavedAddressRequest[zoneId=" + zoneId + ", municipality=" + municipality + "]";
    }
}
