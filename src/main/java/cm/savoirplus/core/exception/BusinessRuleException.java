package cm.savoirplus.core.exception;

/**
 * Violation d'une règle métier à restituer dans le formulaire ou la vue courante.
 */
public class BusinessRuleException extends RuntimeException {

    private final String messageKey;

    public BusinessRuleException(String messageKey) {
        super(messageKey);
        this.messageKey = messageKey;
    }

    public String getMessageKey() {
        return messageKey;
    }
}
