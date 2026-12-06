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
}
