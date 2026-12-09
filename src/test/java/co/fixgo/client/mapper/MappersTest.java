package co.fixgo.client.mapper;

import static org.assertj.core.api.Assertions.assertThat;

import co.fixgo.client.dto.ClientProfileResponse;
import co.fixgo.client.dto.CreateClientRequest;
import co.fixgo.client.dto.SavedAddressRequest;
import co.fixgo.client.dto.SavedAddressResponse;
import co.fixgo.client.dto.UpdateProfileRequest;
import co.fixgo.client.dto.VehicleRequest;
import co.fixgo.client.dto.VehicleResponse;
import co.fixgo.client.model.ClientProfile;
import co.fixgo.client.model.SavedAddress;
import co.fixgo.client.model.Vehicle;
import org.junit.jupiter.api.Test;

class MappersTest {

    private final ClientProfileMapper profiles = new ClientProfileMapperImpl();
    private final SavedAddressMapper addresses = new SavedAddressMapperImpl();
    private final VehicleMapper vehicles = new VehicleMapperImpl();

    @Test
    void profileCreateUpdateAndResponse() {
        ClientProfile p = profiles.toEntity(new CreateClientRequest(7L, " Ana Perez ", " 3001234567 "));
        assertThat(p.getAccountId()).isEqualTo(7L);
        assertThat(p.getFullName()).isEqualTo("Ana Perez");
        assertThat(p.getPhone()).isEqualTo("3001234567");

        profiles.update(new UpdateProfileRequest("Ana M", "3109999999"), p);
        ClientProfileResponse r = profiles.toResponse(p);
        assertThat(r.fullName()).isEqualTo("Ana M");
        assertThat(r.phone()).isEqualTo("3109999999");
        assertThat(r.accountId()).isEqualTo(7L);
        assertThat(r.active()).isTrue();
    }

    @Test
    void addressCreateUpdateAndResponse() {
        ClientProfile owner = new ClientProfile(1L, "Ana", "300");
        SavedAddress a = addresses.toEntity(
            new SavedAddressRequest(3L, " Neiva ", "  ", " Calle 1 # 2-3 ", ""), owner);
        assertThat(a.getClient()).isSameAs(owner);
        assertThat(a.getMunicipality()).isEqualTo("Neiva");
        assertThat(a.getNeighborhood()).isNull();
        assertThat(a.getReferencePoint()).isNull();
        assertThat(a.getAddress()).isEqualTo("Calle 1 # 2-3");

        addresses.update(new SavedAddressRequest(4L, "Pitalito", "Centro", "Carrera 5", "Parque"), a);
        SavedAddressResponse r = addresses.toResponse(a);
        assertThat(r.zoneId()).isEqualTo(4L);
        assertThat(r.municipality()).isEqualTo("Pitalito");
        assertThat(r.neighborhood()).isEqualTo("Centro");
        assertThat(r.address()).isEqualTo("Carrera 5");
        assertThat(r.referencePoint()).isEqualTo("Parque");
        assertThat(r.active()).isTrue();
    }

    @Test
    void vehicleCreateUpdateAndResponseLeaveNormalizationToTheModel() {
        ClientProfile owner = new ClientProfile(1L, "Ana", "300");
        Vehicle v = vehicles.toEntity(new VehicleRequest("abc 123", " Mazda ", " Sedan "), owner);
        assertThat(v.getPlate()).isEqualTo("ABC123");
        assertThat(v.getBrand()).isEqualTo("Mazda");

        vehicles.update(new VehicleRequest(" xyz 789 ", "Kia", "Moto"), v);
        VehicleResponse r = vehicles.toResponse(v);
        assertThat(r.plate()).isEqualTo("XYZ789");
        assertThat(r.brand()).isEqualTo("Kia");
        assertThat(r.type()).isEqualTo("Moto");
        assertThat(r.active()).isTrue();
    }
}
