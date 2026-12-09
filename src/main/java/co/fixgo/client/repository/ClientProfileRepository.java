package co.fixgo.client.repository;

import co.fixgo.client.model.ClientProfile;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClientProfileRepository extends JpaRepository<ClientProfile, Long> {

    Optional<ClientProfile> findByAccountId(Long accountId);

    boolean existsByAccountId(Long accountId);
}
