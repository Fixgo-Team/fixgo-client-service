package co.fixgo.client.exception;

import org.springframework.http.HttpStatus;

/** HTTP 404. Pass a stable code (e.g. PLATE_ALREADY_EXISTS) and a message without personal data. */
public class ResourceNotFoundException extends ClientServiceException {

    public ResourceNotFoundException(String code, String message) {
        super(code, HttpStatus.NOT_FOUND, message);
    }
}
