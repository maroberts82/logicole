package logicole.common.general.exception;

public class VerificationException extends ApplicationException {
    public VerificationException(String message) {
        super(message);
    }
    public VerificationException(String message, Throwable cause) {
        super(message, cause);
    }
}
