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
import co.fixgo.client.mapper.ClientProfileMapperImpl;
import co.fixgo.client.model.ClientProfile;
import co.fixgo.client.repository.ClientProfileRepository;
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
    @Mock AuditService audit;

    ClientProfileService service;

    @BeforeEach
    void setUp() {
        service = new ClientProfileServiceImpl(profiles, new ClientProfileMapperImpl(), audit);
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
}
