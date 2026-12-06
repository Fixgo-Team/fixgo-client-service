package co.fixgo.client.mapper;

import co.fixgo.client.dto.VehicleRequest;
import co.fixgo.client.dto.VehicleResponse;
import co.fixgo.client.model.ClientProfile;
import co.fixgo.client.model.Vehicle;

public interface VehicleMapper {

    /** The plate is normalized by the model, not here. */
    Vehicle toEntity(VehicleRequest request, ClientProfile owner);

    void update(VehicleRequest request, Vehicle vehicle);

    VehicleResponse toResponse(Vehicle vehicle);
}
