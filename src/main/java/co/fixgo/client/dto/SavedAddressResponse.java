package co.fixgo.client.dto;

public record SavedAddressResponse(Long id, Long zoneId, String municipality, String neighborhood,
                                   String address, String referencePoint, boolean active) {

    /** address is sensitive: excluded on purpose. */
    @Override
    public String toString() {
        return "SavedAddressResponse[id=" + id + ", zoneId=" + zoneId + ", active=" + active + "]";
    }
}
