package logicole.common.general.exception;

public class FinanceUpdateException extends ApplicationException {
    public FinanceUpdateException(String message) {
        super(message);
    }

    public FinanceUpdateException(String message, Throwable cause) {
        super(message, cause);
    }
}
