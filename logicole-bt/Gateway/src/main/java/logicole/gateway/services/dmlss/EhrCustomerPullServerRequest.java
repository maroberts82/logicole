package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssServerRef;

import java.util.Date;

public class EhrCustomerPullServerRequest extends DmlssServerFunctionRequest {
    public Date startingEquipmentRecordDate;

    EhrCustomerPullServerRequest(DmlssServerRef dmlssServerRef, EhrCustomerPullRequest ehrCustomerPullRequest) {
        super(dmlssServerRef, ehrCustomerPullRequest);
    }
}
