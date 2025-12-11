package logicole.gateway.services.abi.referencedata;


import logicole.apis.abi.referencedata.IReferenceDataMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class ReferenceDataMicroserviceClient extends MicroserviceClient<IReferenceDataMicroserviceApi> {
    public ReferenceDataMicroserviceClient () {
        super(IReferenceDataMicroserviceApi.class, "logicole-abi");
    }

    @Produces
    public IReferenceDataMicroserviceApi getReferenceDataService() {
        return createClient();
    }
}


