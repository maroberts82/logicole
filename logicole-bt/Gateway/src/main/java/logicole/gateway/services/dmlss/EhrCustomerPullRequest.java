package logicole.gateway.services.dmlss;

import logicole.common.datamodels.reccurringfunctions.RecurringFunction;

public class EhrCustomerPullRequest extends DmlssFunctionRequest {
    public EhrCustomerPullRequest(RecurringFunction recurringFunction) {
        super(EDmlssFunctionDefinition.EHR_CUSTOMER_PULL, recurringFunction);
    }
}
