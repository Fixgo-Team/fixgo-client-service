package co.fixgo.client.exception;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.time.Instant;
import java.util.List;

/** Standard error body of the service. Never carries submitted values (phone, address...). */
@JsonInclude(JsonInclude.Include.NON_NULL)
@io.swagger.v3.oas.annotations.media.Schema(description = "Standard error body")
public record ErrorResponse(Instant timestamp, int status, String error, String code, String message,
                            String path, List<FieldError> fieldErrors) {

    /** Only the field name and the broken rule, never the rejected value. */
    public record FieldError(String field, String message) {
    }
}
