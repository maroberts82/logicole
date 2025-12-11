package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssServerFunction;
import logicole.gateway.services.system.SystemService;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.mail.MessagingException;

@ApplicationScoped
public class NerCustodianPullServerProcessor extends DmlssServerFunctionProcessor {
    @Inject
    SystemService systemService;

    @Override
    public DmlssServerFunctionRequest executeSpecificFunctionality(DmlssServerFunctionRequest dmlssServerFunctionRequest) {
        NerCustodianPullServerRequest nerCustodianPullServerRequest = (NerCustodianPullServerRequest) dmlssServerFunctionRequest;
        DmlssServerFunction dmlssServerFunction = dmlssService.getDmlssServerFunction(dmlssServerFunctionRequest.dmlssServerRef.id, dmlssServerFunctionRequest.dmlssFunctionRequest.dmlssFunctionDefinition.id);

        String dodaac = dmlssServerFunctionRequest.dmlssServerRef.dodaac;
        try {
            systemService.getDmlssSiteNerCustomer(dodaac);
        } catch (MessagingException e) {
            throw new RuntimeException("Cannot retrieve NER Customers", e);
        }

        return nerCustodianPullServerRequest;
    }

}
