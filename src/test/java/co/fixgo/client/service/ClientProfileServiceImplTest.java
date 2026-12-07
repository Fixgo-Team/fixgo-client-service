package co.fixgo.client.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.fixgo.client.dto.CreateClientRequest;
import co.fixgo.client.exception.ConflictException;
import co.fixgo.client.exception.ResourceNotFoundException;
import co.fixgo.client.mapper.ClientProfileMapperImpl;
import co.fixgo.client.model.ClientProfile;
import co.fixgo.client.repository.ClientProfileRepository;
import co.fixgo.client.repository.SavedAddressRepository;
import co.fixgo.client.repository.VehicleRepository;
import java.util.Optional;
import co.fixgo.client.service.impl.ClientProfileServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;

@ExtendWith(MockitoExtension.class)
class ClientProfileServiceImplTest {

    @Mock ClientProfileRepository profiles;
    @Mock SavedAddressRepository addresses;
    @Mock VehicleRepository vehicles;
    @Mock AuditService audit;

    ClientProfileService service;

    @BeforeEach
    void setUp() {
        service = new ClientProfileServiceImpl(profiles, addresses, vehicles, new ClientProfileMapperImpl(), audit,
            new co.fixgo.client.service.impl.NoCreationDelay());
    }

    private static CreateClientRequest request() {
        return new CreateClientRequest(42L, " Ana Perez ", "3001234567");
    }

    @Test
    void createsTheProfileAndAuditsTheSuccess() {
        when(profiles.existsByAccountId(42L)).thenReturn(false);

        service.create(request());

        ArgumentCaptor<ClientProfile> saved = ArgumentCaptor.forClass(ClientProfile.class);
        verify(profiles).saveAndFlush(saved.capture());
        assertThat(saved.getValue().getAccountId()).isEqualTo(42L);
        assertThat(saved.getValue().getFullName()).isEqualTo("Ana Perez");
        verify(audit).success(42L, "CLIENT_PROFILE_CREATE");
        verify(audit, never()).failure(any(), any());
    }

    @Test
    void rejectsADuplicateAccountAndAuditsTheFailure() {
        when(profiles.existsByAccountId(42L)).thenReturn(true);

        assertThatThrownBy(() -> service.create(request()))
            .isInstanceOf(ConflictException.class)
            .extracting("code").isEqualTo("CLIENT_PROFILE_ALREADY_EXISTS");

        verify(profiles, never()).saveAndFlush(any());
        verify(audit).failure(42L, "CLIENT_PROFILE_CREATE");
        verify(audit, never()).success(any(), any());
    }

    @Test
    void aConcurrentDuplicateIsAlsoAConflict() {
        when(profiles.existsByAccountId(42L)).thenReturn(false);
        doThrow(new DataIntegrityViolationException("duplicate")).when(profiles).saveAndFlush(any());

        assertThatThrownBy(() -> service.create(request())).isInstanceOf(ConflictException.class);

        verify(audit).failure(42L, "CLIENT_PROFILE_CREATE");
        verify(audit, never()).success(any(), any());
    }

    private ClientProfile storedProfile() {
        ClientProfile profile = new ClientProfile(42L, "Ana Perez", "3001234567");
        profile.setId(7L);
        return profile;
    }

    @Test
    void deletesAProfileWithoutDependentsAndAuditsIt() {
        ClientProfile profile = storedProfile();
        when(profiles.findByAccountId(42L)).thenReturn(Optional.of(profile));
        when(addresses.existsByClientId(7L)).thenReturn(false);
        when(vehicles.existsByClientId(7L)).thenReturn(false);

        service.deleteByAccountId(42L);

        verify(profiles).delete(profile);
        verify(audit).success(42L, "CLIENT_PROFILE_DELETE");
        verify(audit, never()).failure(any(), any());
    }

    @Test
    void unknownAccountIsNotFoundAndNotAudited() {
        when(profiles.findByAccountId(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.deleteByAccountId(42L))
            .isInstanceOf(ResourceNotFoundException.class)
            .extracting("code").isEqualTo("CLIENT_PROFILE_NOT_FOUND");

        verify(profiles, never()).delete(any());
        verify(audit, never()).success(any(), any());
        verify(audit, never()).failure(any(), any());
    }

    @Test
    void refusesToDeleteAProfileWithSavedAddresses() {
        when(profiles.findByAccountId(42L)).thenReturn(Optional.of(storedProfile()));
        when(addresses.existsByClientId(7L)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteByAccountId(42L))
            .isInstanceOf(ConflictException.class)
            .extracting("code").isEqualTo("CLIENT_PROFILE_HAS_DEPENDENTS");

        verify(profiles, never()).delete(any());
        verify(audit).failure(42L, "CLIENT_PROFILE_DELETE");
    }

    @Test
    void refusesToDeleteAProfileWithSavedVehicles() {
        when(profiles.findByAccountId(42L)).thenReturn(Optional.of(storedProfile()));
        when(addresses.existsByClientId(7L)).thenReturn(false);
        when(vehicles.existsByClientId(7L)).thenReturn(true);

        assertThatThrownBy(() -> service.deleteByAccountId(42L)).isInstanceOf(ConflictException.class);

        verify(profiles, never()).delete(any());
        verify(audit).failure(42L, "CLIENT_PROFILE_DELETE");
    }
}
