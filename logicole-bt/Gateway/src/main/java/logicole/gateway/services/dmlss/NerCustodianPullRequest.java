package logicole.gateway.services.dmlss;

import logicole.common.datamodels.reccurringfunctions.RecurringFunction;

public class NerCustodianPullRequest extends DmlssFunctionRequest {
    public NerCustodianPullRequest(RecurringFunction recurringFunction) {
        super(EDmlssFunctionDefinition.NER_CUSTODIAN_PULL, recurringFunction);
    }
}
