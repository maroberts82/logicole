package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssServer;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
@Named("EHR Customer Pull")
public class EhrCustomerPullProcessor extends DmlssFunctionProcessor {

    @Inject
    EhrCustomerPullServerProcessor serverProcessor;

    @Override
    public DmlssFunctionRequest createRequest(RecurringFunction recurringFunction) {
        return new EhrCustomerPullRequest(recurringFunction);
    }

    @Override
    public DmlssFunctionRequest executeSpecificFunctionality(DmlssFunctionRequest dmlssFunctionRequest) {
        EhrCustomerPullRequest ehrCustomerPullRequest = (EhrCustomerPullRequest) dmlssFunctionRequest;
        List<DmlssServer> dmlssServers = dmlssService.getDmlssServersForFunction(dmlssFunctionRequest.dmlssFunctionDefinition.id);

        List<EhrCustomerPullServerRequest> serverRequests =
                dmlssServers.stream()
                        .map((dmlssServer) -> new EhrCustomerPullServerRequest(dmlssServer.getRef(), ehrCustomerPullRequest))
                        .collect(Collectors.toList());

        serverProcessor.executeServerRequests(serverRequests);

        return ehrCustomerPullRequest;
    }
}
