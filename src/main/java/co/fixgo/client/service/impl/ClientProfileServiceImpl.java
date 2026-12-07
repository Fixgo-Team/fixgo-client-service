package co.fixgo.client.service.impl;

import co.fixgo.client.dto.CreateClientRequest;
import co.fixgo.client.exception.ConflictException;
import co.fixgo.client.exception.ResourceNotFoundException;
import co.fixgo.client.mapper.ClientProfileMapper;
import co.fixgo.client.model.ClientProfile;
import co.fixgo.client.repository.ClientProfileRepository;
import co.fixgo.client.repository.SavedAddressRepository;
import co.fixgo.client.repository.VehicleRepository;
import co.fixgo.client.service.AuditService;
import co.fixgo.client.service.ClientProfileService;
import co.fixgo.client.service.CreationDelay;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientProfileServiceImpl implements ClientProfileService {

    static final String ACTION_CREATE = "CLIENT_PROFILE_CREATE";
    static final String ALREADY_EXISTS = "CLIENT_PROFILE_ALREADY_EXISTS";
    private static final String ALREADY_EXISTS_MESSAGE = "The account already has a client profile";

    static final String ACTION_DELETE = "CLIENT_PROFILE_DELETE";
    static final String NOT_FOUND = "CLIENT_PROFILE_NOT_FOUND";
    static final String HAS_DEPENDENTS = "CLIENT_PROFILE_HAS_DEPENDENTS";

    private final ClientProfileRepository profiles;
    private final SavedAddressRepository addresses;
    private final VehicleRepository vehicles;
    private final ClientProfileMapper mapper;
    private final AuditService audit;
    private final CreationDelay creationDelay;

    public ClientProfileServiceImpl(ClientProfileRepository profiles, SavedAddressRepository addresses,
                                    VehicleRepository vehicles, ClientProfileMapper mapper, AuditService audit,
                                    CreationDelay creationDelay) {
        this.profiles = profiles;
        this.addresses = addresses;
        this.vehicles = vehicles;
        this.mapper = mapper;
        this.audit = audit;
        this.creationDelay = creationDelay;
    }

    @Override
    @Transactional
    public void create(CreateClientRequest request) {
        creationDelay.beforeCreate();
        Long accountId = request.accountId();
        if (profiles.existsByAccountId(accountId)) {
            audit.failure(accountId, ACTION_CREATE);
            throw new ConflictException(ALREADY_EXISTS, ALREADY_EXISTS_MESSAGE);
        }
        ClientProfile profile = mapper.toEntity(request);
        try {
            profiles.saveAndFlush(profile);
        } catch (DataIntegrityViolationException e) {
            // Two concurrent calls for the same account: the unique key on account_id decides.
            audit.failure(accountId, ACTION_CREATE);
            throw new ConflictException(ALREADY_EXISTS, ALREADY_EXISTS_MESSAGE);
        }
        audit.success(accountId, ACTION_CREATE);
    }

    @Override
    @Transactional
    public void deleteByAccountId(Long accountId) {
        // An unknown account is not audited: the compensation is idempotent and nothing changed.
        ClientProfile profile = profiles.findByAccountId(accountId)
            .orElseThrow(() -> new ResourceNotFoundException(NOT_FOUND, "The account has no client profile"));
        Long clientId = profile.getId();
        if (addresses.existsByClientId(clientId) || vehicles.existsByClientId(clientId)) {
            audit.failure(accountId, ACTION_DELETE);
            throw new ConflictException(HAS_DEPENDENTS,
                "The client profile has saved addresses or vehicles and cannot be deleted");
        }
        profiles.delete(profile);
        profiles.flush();
        audit.success(accountId, ACTION_DELETE);
    }
}
