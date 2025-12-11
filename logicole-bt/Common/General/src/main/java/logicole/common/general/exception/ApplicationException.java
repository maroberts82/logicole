package logicole.common.general.exception;

public class ApplicationException extends RuntimeException {

    public ApplicationException(Throwable t){
        this(t.getMessage(), t);
    }

    public ApplicationException(String message) {
        super(message);
    }

    public ApplicationException(String message, Throwable cause) {
        super(message, cause);
    }

}
