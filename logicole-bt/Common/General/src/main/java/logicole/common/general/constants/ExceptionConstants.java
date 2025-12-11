package logicole.common.general.constants;

import javax.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class ExceptionConstants {
    public static final Integer INVALID_CREDENTIALS_EXCEPTION = 401;
    public static final Integer APP_EXCEPTION = 470;
    public static final Integer UNAUTHORIZED_ENDPOINT_EXCEPTION = 471;
    public static final String GENERIC_ERROR_MSG = "error processing request";
    public static final String CUSTOM_ERROR_MSG_HEADER_KEY = "CUSTOM_ERROR_MESSAGE";
    public static final String ERROR_MSG_DELIMITER = "*";
    public static final int SYSTEM_EXCEPTION = 500;
}
