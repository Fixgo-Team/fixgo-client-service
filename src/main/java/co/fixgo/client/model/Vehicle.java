package co.fixgo.client.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Locale;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/**
 * Saved vehicle (RF1.10). The plate is unique per client account.
 * Design decision (not in the SRS): the plate is stored normalized (upper case, no whitespace)
 * so "abc 123" and "ABC123" count as the same plate. Its format is NOT validated.
 */
@Entity
@Table(name = "vehicles")
@Getter
@NoArgsConstructor
public class Vehicle {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false, updatable = false)
    private ClientProfile client;

    @Column(nullable = false, length = 10)
    private String plate;

    @Setter
    @Column(nullable = false, length = 50)
    private String brand;

    @Setter
    @Column(nullable = false, length = 50)
    private String type;

    @Setter
    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Vehicle(ClientProfile client, String plate, String brand, String type) {
        this.client = client;
        this.plate = normalizePlate(plate);
        this.brand = brand;
        this.type = type;
    }

    public void setPlate(String plate) {
        this.plate = normalizePlate(plate);
    }

    /** Upper case without any whitespace. Null stays null. */
    public static String normalizePlate(String plate) {
        return plate == null ? null : plate.replaceAll("\\s+", "").toUpperCase(Locale.ROOT);
    }

    @Override
    public String toString() {
        return "Vehicle[id=" + id + ", plate=" + plate + ", active=" + active + "]";
    }
}
