package co.fixgo.client.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/** Saved address (RF1.9). The street address is encrypted at rest (RNF-17). */
@Entity
@Table(name = "saved_addresses")
@Getter
@Setter
@NoArgsConstructor
public class SavedAddress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_id", nullable = false, updatable = false)
    private ClientProfile client;

    /** Logical reference to a service-catalog zone (no FK, BD-03). */
    @Column(name = "zone_id", nullable = false)
    private Long zoneId;

    @Column(nullable = false, length = 100)
    private String municipality;

    @Column(length = 100)
    private String neighborhood;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(nullable = false)
    private String address;

    @Column(name = "reference_point")
    private String referencePoint;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public SavedAddress(ClientProfile client, Long zoneId, String municipality, String neighborhood,
                        String address, String referencePoint) {
        this.client = client;
        this.zoneId = zoneId;
        this.municipality = municipality;
        this.neighborhood = neighborhood;
        this.address = address;
        this.referencePoint = referencePoint;
    }

    /** address is sensitive: excluded on purpose (as is the client, to avoid lazy loading). */
    @Override
    public String toString() {
        return "SavedAddress[id=" + id + ", zoneId=" + zoneId + ", municipality=" + municipality
            + ", active=" + active + "]";
    }
}
