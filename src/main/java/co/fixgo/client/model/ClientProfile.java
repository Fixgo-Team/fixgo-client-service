package co.fixgo.client.model;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

/** Client profile (V1/V3): name and encrypted phone. Account data lives in auth-service. */
@Entity
@Table(name = "client_profiles")
@Getter
@Setter
@NoArgsConstructor
public class ClientProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Logical reference to the auth-service account (no FK, BD-03). */
    @Column(name = "account_id", nullable = false, updatable = false)
    private Long accountId;

    @Column(name = "full_name", nullable = false, length = 150)
    private String fullName;

    @Convert(converter = EncryptedStringConverter.class)
    @Column(nullable = false)
    private String phone;

    @Column(nullable = false)
    private boolean active = true;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public ClientProfile(Long accountId, String fullName, String phone) {
        this.accountId = accountId;
        this.fullName = fullName;
        this.phone = phone;
    }

    /** phone is sensitive: excluded on purpose. */
    @Override
    public String toString() {
        return "ClientProfile[id=" + id + ", accountId=" + accountId + ", active=" + active + "]";
    }
}
