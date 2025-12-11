package logicole.common.general.exception;

public class CommunicationException extends ApplicationException {
    public CommunicationException(String message){
        super(message);
    }

    public CommunicationException(Throwable t){
        super(t);
    }

    public CommunicationException(String message, Throwable t){
        super(message, t);
    }
}
