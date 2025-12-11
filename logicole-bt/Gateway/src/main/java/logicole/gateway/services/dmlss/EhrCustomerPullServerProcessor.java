package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssServerFunction;
import logicole.gateway.services.ehr.EhrExternalService;
import logicole.gateway.services.ehr.EhrInternalService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EhrCustomerPullServerProcessor extends DmlssServerFunctionProcessor {
    @Inject
    EhrExternalService ehrExternalService;

    @Inject
    EhrInternalService ehrInternalService;

    @Override
    public DmlssServerFunctionRequest executeSpecificFunctionality(DmlssServerFunctionRequest dmlssServerFunctionRequest) {
        EhrCustomerPullServerRequest ehrCustomerPullServerRequest = (EhrCustomerPullServerRequest) dmlssServerFunctionRequest;
        DmlssServerFunction dmlssServerFunction = dmlssService.getDmlssServerFunction(dmlssServerFunctionRequest.dmlssServerRef.id, dmlssServerFunctionRequest.dmlssFunctionRequest.dmlssFunctionDefinition.id);
        String dodaac = dmlssServerFunctionRequest.dmlssServerRef.dodaac;

        ehrInternalService.processEhrCustomerPull(dodaac);

        return ehrCustomerPullServerRequest;
    }

}
