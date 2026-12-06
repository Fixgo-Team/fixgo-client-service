package co.fixgo.client.dto;

/** The client's own view of their profile (includes phone). RF5.5 will use a separate internal DTO. */
@io.swagger.v3.oas.annotations.media.Schema(description = "The client's own profile")
public record ClientProfileResponse(Long id, Long accountId, String fullName, String phone, boolean active) {

    /** phone is sensitive: excluded on purpose. */
    @Override
    public String toString() {
        return "ClientProfileResponse[id=" + id + ", accountId=" + accountId + ", active=" + active + "]";
    }
}
