package co.fixgo.client.service;

import co.fixgo.client.dto.CreateClientRequest;

/** Client profile operations called by auth-service through /internal/clients (RF1.1, V2). */
public interface ClientProfileService {

    /**
     * Creates the profile of a freshly registered account.
     *
     * @throws co.fixgo.client.exception.ConflictException if the account already has a profile
     */
    void create(CreateClientRequest request);

    /**
     * Compensation of a failed registration (V2): physically removes a profile that was just created and
     * has no history. RN-08 forbids physical deletes of finished data, so a profile that already has saved
     * addresses or vehicles is refused instead of deleted.
     *
     * @throws co.fixgo.client.exception.ResourceNotFoundException if the account has no profile
     * @throws co.fixgo.client.exception.ConflictException if the profile has addresses or vehicles
     */
    void deleteByAccountId(Long accountId);
}
