package co.fixgo.client.mapper;

import co.fixgo.client.dto.ClientProfileResponse;
import co.fixgo.client.dto.CreateClientRequest;
import co.fixgo.client.dto.UpdateProfileRequest;
import co.fixgo.client.model.ClientProfile;
import org.springframework.stereotype.Component;

@Component
public class ClientProfileMapperImpl implements ClientProfileMapper {

    @Override
    public ClientProfile toEntity(CreateClientRequest request) {
        return new ClientProfile(request.accountId(), request.fullName().strip(), request.phone().strip());
    }

    @Override
    public void update(UpdateProfileRequest request, ClientProfile profile) {
        profile.setFullName(request.fullName().strip());
        profile.setPhone(request.phone().strip());
    }

    @Override
    public ClientProfileResponse toResponse(ClientProfile profile) {
        return new ClientProfileResponse(profile.getId(), profile.getAccountId(), profile.getFullName(),
            profile.getPhone(), profile.isActive());
    }
}
