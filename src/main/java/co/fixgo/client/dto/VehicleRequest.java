package co.fixgo.client.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The plate format is not validated; it is normalized by the model (upper case, no whitespace). */
public record VehicleRequest(
    @NotBlank @Size(max = ClientLimits.PLATE) String plate,
    @NotBlank @Size(max = ClientLimits.BRAND) String brand,
    @NotBlank @Size(max = ClientLimits.VEHICLE_TYPE) String type) {
}
