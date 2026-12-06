package co.fixgo.client.mapper;

import co.fixgo.client.dto.VehicleRequest;
import co.fixgo.client.dto.VehicleResponse;
import co.fixgo.client.model.ClientProfile;
import co.fixgo.client.model.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class VehicleMapperImpl implements VehicleMapper {

    @Override
    public Vehicle toEntity(VehicleRequest r, ClientProfile owner) {
        return new Vehicle(owner, r.plate(), r.brand().strip(), r.type().strip());
    }

    @Override
    public void update(VehicleRequest r, Vehicle v) {
        v.setPlate(r.plate());
        v.setBrand(r.brand().strip());
        v.setType(r.type().strip());
    }

    @Override
    public VehicleResponse toResponse(Vehicle v) {
        return new VehicleResponse(v.getId(), v.getPlate(), v.getBrand(), v.getType(), v.isActive());
    }
}
