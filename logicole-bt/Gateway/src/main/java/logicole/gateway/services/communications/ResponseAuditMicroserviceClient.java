package logicole.gateway.services.communications;

import logicole.apis.communications.IResponseAuditMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class ResponseAuditMicroserviceClient extends MicroserviceClient<IResponseAuditMicroserviceApi> {
    public ResponseAuditMicroserviceClient() {
        super(IResponseAuditMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IResponseAuditMicroserviceApi getResponseAuditApi() {
        return createClient();
    }
}
