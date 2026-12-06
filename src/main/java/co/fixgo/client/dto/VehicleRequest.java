package co.fixgo.client.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The plate format is not validated; it is normalized by the model (upper case, no whitespace). */
@Schema(description = "Saved vehicle; the plate is stored in upper case without spaces")
public record VehicleRequest(
    @Schema(description = "Plate, any case and spacing", example = "abc 123")     @NotBlank @Size(max = ClientLimits.PLATE) String plate,
    @NotBlank @Size(max = ClientLimits.BRAND) String brand,
    @NotBlank @Size(max = ClientLimits.VEHICLE_TYPE) String type) {
}
