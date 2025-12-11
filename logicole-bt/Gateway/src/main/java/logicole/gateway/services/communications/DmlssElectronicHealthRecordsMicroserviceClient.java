package logicole.gateway.services.communications;

import logicole.apis.communications.IDmlssEhrMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class DmlssElectronicHealthRecordsMicroserviceClient extends MicroserviceClient<IDmlssEhrMicroserviceApi> {
    public DmlssElectronicHealthRecordsMicroserviceClient() {
        super(IDmlssEhrMicroserviceApi.class, "logicole-communications");
    }

    @Produces
    public IDmlssEhrMicroserviceApi getDmlssEhrMicroserviceApi() {
        return createClient();
    }
}
