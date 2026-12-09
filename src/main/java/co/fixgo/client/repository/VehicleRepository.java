package co.fixgo.client.repository;

import co.fixgo.client.model.Vehicle;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface VehicleRepository extends JpaRepository<Vehicle, Long> {

    List<Vehicle> findByClientIdAndActiveTrue(Long clientId);

    Optional<Vehicle> findByIdAndClientId(Long id, Long clientId);

    /** Counts inactive rows too: they still hold the client_id foreign key (RN-08). */
    boolean existsByClientId(Long clientId);

    /** Expects an already normalized plate (see Vehicle.normalizePlate). */
    boolean existsByClientIdAndPlate(Long clientId, String plate);
}
