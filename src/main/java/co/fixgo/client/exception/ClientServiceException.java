package co.fixgo.client.exception;

import org.springframework.http.HttpStatus;

/** Base of the domain exceptions: a stable machine-readable code and an HTTP status. */
public abstract class ClientServiceException extends RuntimeException {

    private final String code;
    private final HttpStatus status;

    protected ClientServiceException(String code, HttpStatus status, String message) {
        super(message);
        this.code = code;
        this.status = status;
    }

    public String getCode() {
        return code;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
