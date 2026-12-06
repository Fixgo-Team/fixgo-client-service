package co.fixgo.client.dto;

import static org.assertj.core.api.Assertions.assertThat;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

class DtoValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void validRequestsPass() {
        assertThat(validator.validate(new CreateClientRequest(1L, "Ana", "3001234567"))).isEmpty();
        assertThat(validator.validate(new UpdateProfileRequest("Ana", "3001234567"))).isEmpty();
        assertThat(validator.validate(new SavedAddressRequest(1L, "Neiva", null, "Calle 1", null))).isEmpty();
        assertThat(validator.validate(new VehicleRequest("abc 123", "Mazda", "Sedan"))).isEmpty();
    }

    @Test
    void phoneOnlyNeedsToBeNonBlankAndShort() {
        assertThat(validator.validate(new UpdateProfileRequest("Ana", "abc-xyz"))).isEmpty(); // no format rule
        assertThat(validator.validate(new UpdateProfileRequest("Ana", " "))).hasSize(1);
        assertThat(validator.validate(new UpdateProfileRequest("Ana", "1".repeat(21)))).hasSize(1);
    }

    @Test
    void requiredFieldsAndLengths() {
        assertThat(validator.validate(new CreateClientRequest(null, "", "1"))).hasSize(2);
        assertThat(validator.validate(new SavedAddressRequest(null, " ", "x".repeat(101), "", "r".repeat(256))))
            .hasSize(5);
        assertThat(validator.validate(new VehicleRequest("", "", ""))).hasSize(3);
        assertThat(validator.validate(new VehicleRequest("P".repeat(11), "B".repeat(51), "T".repeat(51))))
            .hasSize(3);
    }

    @Test
    void sensitiveFieldsNeverAppearInToString() {
        assertThat(new CreateClientRequest(1L, "Ana", "3001234567").toString()).doesNotContain("3001234567");
        assertThat(new UpdateProfileRequest("Ana", "3001234567").toString()).doesNotContain("3001234567");
        assertThat(new ClientProfileResponse(1L, 2L, "Ana", "3001234567", true).toString())
            .doesNotContain("3001234567");
        assertThat(new SavedAddressRequest(1L, "Neiva", null, "Calle 1 # 2", null).toString())
            .doesNotContain("Calle 1");
        assertThat(new SavedAddressResponse(1L, 1L, "Neiva", null, "Calle 1 # 2", null, true).toString())
            .doesNotContain("Calle 1");
    }
}
