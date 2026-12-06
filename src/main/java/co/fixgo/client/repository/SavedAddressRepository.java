package co.fixgo.client.repository;

import co.fixgo.client.model.SavedAddress;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SavedAddressRepository extends JpaRepository<SavedAddress, Long> {

    List<SavedAddress> findByClientIdAndActiveTrue(Long clientId);

    Optional<SavedAddress> findByIdAndClientId(Long id, Long clientId);

    /** Counts inactive rows too: they still hold the client_id foreign key (RN-08). */
    boolean existsByClientId(Long clientId);
}
