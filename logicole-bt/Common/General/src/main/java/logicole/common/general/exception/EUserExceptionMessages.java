package logicole.common.general.exception;

public enum EUserExceptionMessages {

    GENERIC("There was a problem processing your request. If the problem persists please contact application support personnel"),
    USER_NOT_FOUND("The user profile, %s, is unregistered or not enabled"),
    ;

    public final String message;

    EUserExceptionMessages(String message) {
        this.message = message;
    }

    @Override
    public String toString() {
        return this.message;
    }
    
}
