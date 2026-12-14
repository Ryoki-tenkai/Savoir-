package cm.savoirplus.core.exception;

/**
 * Accès interdit à une ressource ou action (HTTP 403).
 */
public class ForbiddenException extends RuntimeException {

    public ForbiddenException(String message) {
        super(message);
    }
}
