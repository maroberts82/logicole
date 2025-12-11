package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssServerRef;

public class NerCustodianPullServerRequest extends DmlssServerFunctionRequest {

    NerCustodianPullServerRequest(DmlssServerRef dmlssServerRef, NerCustodianPullRequest nerCustodianPullRequest) {
        super(dmlssServerRef, nerCustodianPullRequest);
    }
}
