package co.fixgo.client.exception;

import org.springframework.http.HttpStatus;

/** HTTP 409. Pass a stable code (e.g. PLATE_ALREADY_EXISTS) and a message without personal data. */
public class ConflictException extends ClientServiceException {

    public ConflictException(String code, String message) {
        super(code, HttpStatus.CONFLICT, message);
    }
}
