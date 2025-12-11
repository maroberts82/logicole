package logicole.gateway.services.finance.workflow;

import logicole.apis.finance.IPurchaseCardAcceptanceWorkflowMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class PurchaseCardAcceptanceMicroserviceClient extends MicroserviceClient<IPurchaseCardAcceptanceWorkflowMicroserviceApi> {
    public PurchaseCardAcceptanceMicroserviceClient() {
        super(IPurchaseCardAcceptanceWorkflowMicroserviceApi.class, "logicole-finance");
    }

    @Produces
    public IPurchaseCardAcceptanceWorkflowMicroserviceApi getIPurchaseCardMicroserviceApi() {
        return createClient();
    }
}
