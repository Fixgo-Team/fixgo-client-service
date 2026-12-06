package co.fixgo.client.mapper;

import co.fixgo.client.dto.SavedAddressRequest;
import co.fixgo.client.dto.SavedAddressResponse;
import co.fixgo.client.model.ClientProfile;
import co.fixgo.client.model.SavedAddress;

public interface SavedAddressMapper {

    /** The owner is resolved by the caller; the mapper never reads the database. */
    SavedAddress toEntity(SavedAddressRequest request, ClientProfile owner);

    void update(SavedAddressRequest request, SavedAddress address);

    SavedAddressResponse toResponse(SavedAddress address);
}
