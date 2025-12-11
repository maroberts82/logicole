package logicole.gateway.services.finance.ingest;

import logicole.apis.finance.IFinanceIngestMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class FinanceIngestMicroserviceClient extends MicroserviceClient<IFinanceIngestMicroserviceApi> {
    public FinanceIngestMicroserviceClient(){
        super(IFinanceIngestMicroserviceApi.class, "logicole-finance");
    }

    @Produces
    public IFinanceIngestMicroserviceApi getMicroserviceApi() {
        return createClient();
    }

}
