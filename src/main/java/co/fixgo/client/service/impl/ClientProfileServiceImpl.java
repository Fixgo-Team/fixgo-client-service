package co.fixgo.client.service.impl;

import co.fixgo.client.dto.CreateClientRequest;
import co.fixgo.client.exception.ConflictException;
import co.fixgo.client.mapper.ClientProfileMapper;
import co.fixgo.client.model.ClientProfile;
import co.fixgo.client.repository.ClientProfileRepository;
import co.fixgo.client.service.AuditService;
import co.fixgo.client.service.ClientProfileService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClientProfileServiceImpl implements ClientProfileService {

    static final String ACTION_CREATE = "CLIENT_PROFILE_CREATE";
    static final String ALREADY_EXISTS = "CLIENT_PROFILE_ALREADY_EXISTS";
    private static final String ALREADY_EXISTS_MESSAGE = "The account already has a client profile";

    private final ClientProfileRepository profiles;
    private final ClientProfileMapper mapper;
    private final AuditService audit;

    public ClientProfileServiceImpl(ClientProfileRepository profiles, ClientProfileMapper mapper, AuditService audit) {
        this.profiles = profiles;
        this.mapper = mapper;
        this.audit = audit;
    }

    @Override
    @Transactional
    public void create(CreateClientRequest request) {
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
}
