package logicole.gateway.services.communications;

import logicole.apis.communications.IDmlssCommunicationsMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class DmlssCommunicationsMicroserviceClient extends MicroserviceClient<IDmlssCommunicationsMicroserviceApi> {
    public DmlssCommunicationsMicroserviceClient() {
        super(IDmlssCommunicationsMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IDmlssCommunicationsMicroserviceApi getDmlssMicroserviceApi() {
        return createClient();
    }
}