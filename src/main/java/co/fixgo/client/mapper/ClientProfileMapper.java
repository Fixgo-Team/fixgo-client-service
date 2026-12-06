package co.fixgo.client.mapper;

import co.fixgo.client.dto.ClientProfileResponse;
import co.fixgo.client.dto.CreateClientRequest;
import co.fixgo.client.dto.UpdateProfileRequest;
import co.fixgo.client.model.ClientProfile;

public interface ClientProfileMapper {

    ClientProfile toEntity(CreateClientRequest request);

    void update(UpdateProfileRequest request, ClientProfile profile);

    ClientProfileResponse toResponse(ClientProfile profile);
}
