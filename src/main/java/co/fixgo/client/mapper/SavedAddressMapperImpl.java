package co.fixgo.client.mapper;

import co.fixgo.client.dto.SavedAddressRequest;
import co.fixgo.client.dto.SavedAddressResponse;
import co.fixgo.client.model.ClientProfile;
import co.fixgo.client.model.SavedAddress;
import org.springframework.stereotype.Component;

@Component
public class SavedAddressMapperImpl implements SavedAddressMapper {

    @Override
    public SavedAddress toEntity(SavedAddressRequest r, ClientProfile owner) {
        return new SavedAddress(owner, r.zoneId(), r.municipality().strip(), blankToNull(r.neighborhood()),
            r.address().strip(), blankToNull(r.referencePoint()));
    }

    @Override
    public void update(SavedAddressRequest r, SavedAddress a) {
        a.setZoneId(r.zoneId());
        a.setMunicipality(r.municipality().strip());
        a.setNeighborhood(blankToNull(r.neighborhood()));
        a.setAddress(r.address().strip());
        a.setReferencePoint(blankToNull(r.referencePoint()));
    }

    @Override
    public SavedAddressResponse toResponse(SavedAddress a) {
        return new SavedAddressResponse(a.getId(), a.getZoneId(), a.getMunicipality(), a.getNeighborhood(),
            a.getAddress(), a.getReferencePoint(), a.isActive());
    }

    private static String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.strip();
    }
}
