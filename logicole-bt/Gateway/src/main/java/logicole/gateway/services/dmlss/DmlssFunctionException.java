package logicole.gateway.services.dmlss;

import logicole.common.general.exception.ApplicationException;

public class DmlssFunctionException extends ApplicationException {
    public final DmlssFunctionRequest dmlssFunctionRequest;

    public DmlssFunctionException(DmlssFunctionRequest dmlssFunctionRequest, Exception e){
        super(e.getMessage(), e);

        this.dmlssFunctionRequest = dmlssFunctionRequest;
    }
}
