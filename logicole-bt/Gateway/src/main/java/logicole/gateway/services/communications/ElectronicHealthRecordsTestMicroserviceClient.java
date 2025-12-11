package logicole.gateway.services.communications;

import logicole.apis.communications.IEhrTestMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class ElectronicHealthRecordsTestMicroserviceClient extends MicroserviceClient<IEhrTestMicroserviceApi> {
    public ElectronicHealthRecordsTestMicroserviceClient() {
        super(IEhrTestMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IEhrTestMicroserviceApi getDmlssEhrMicroserviceApi() {
        return createClient();
    }
}
