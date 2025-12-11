package logicole.gateway.services.dmlss;

import logicole.common.datamodels.dmlss.DmlssServer;
import logicole.common.datamodels.reccurringfunctions.RecurringFunction;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.inject.Named;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
@Named("NER Custodian Pull")
public class NerCustodianPullProcessor extends DmlssFunctionProcessor {

    @Inject
    NerCustodianPullServerProcessor serverProcessor;

    @Override
    public DmlssFunctionRequest createRequest(RecurringFunction recurringFunction) {
        return new NerCustodianPullRequest(recurringFunction);
    }

    @Override
    public DmlssFunctionRequest executeSpecificFunctionality(DmlssFunctionRequest dmlssFunctionRequest) {
        NerCustodianPullRequest nerCustodianPullRequest = (NerCustodianPullRequest) dmlssFunctionRequest;
        List<DmlssServer> dmlssServers = dmlssService.getDmlssServersForFunction(dmlssFunctionRequest.dmlssFunctionDefinition.id);

        List<NerCustodianPullServerRequest> serverRequests =
                dmlssServers.stream()
                        .map((dmlssServer) -> new NerCustodianPullServerRequest(dmlssServer.getRef(), nerCustodianPullRequest))
                        .collect(Collectors.toList());

        serverProcessor.executeServerRequests(serverRequests);

        return nerCustodianPullRequest;
    }
}
