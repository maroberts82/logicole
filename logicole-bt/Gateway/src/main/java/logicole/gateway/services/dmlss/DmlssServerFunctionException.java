package logicole.gateway.services.dmlss;

import logicole.common.general.exception.ApplicationException;

public class DmlssServerFunctionException extends ApplicationException {
    public final DmlssServerFunctionRequest dmlssServerFunctionRequest;

    public DmlssServerFunctionException(DmlssServerFunctionRequest dmlssServerFunctionRequest, Exception e){
        super(e.getMessage(), e);

        this.dmlssServerFunctionRequest = dmlssServerFunctionRequest;
    }
}
