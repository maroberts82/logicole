package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssServerFunction;
import logicole.common.datamodels.dmlss.DmlssServerRef;

public abstract class DmlssServerFunctionRequest {
    public final DmlssFunctionRequest dmlssFunctionRequest;
    public final DmlssServerRef dmlssServerRef;

    public DmlssServerFunction.Transaction serverTransaction;

    DmlssServerFunctionRequest(DmlssServerRef dmlssServerRef, DmlssFunctionRequest dmlssFunctionRequest) {
        this.dmlssFunctionRequest = dmlssFunctionRequest;
        this.dmlssServerRef = dmlssServerRef;
    }
}
