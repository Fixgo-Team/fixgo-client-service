package co.fixgo.client.exception;

import org.springframework.http.HttpStatus;

/** HTTP 422. Pass a stable code (e.g. PLATE_ALREADY_EXISTS) and a message without personal data. */
public class BusinessRuleException extends ClientServiceException {

    public BusinessRuleException(String code, String message) {
        super(code, HttpStatus.UNPROCESSABLE_ENTITY, message);
    }
}
