package logicole.gateway.services.abi.referencedata;

import logicole.apis.abi.referencedata.IAbiCollectionMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class AbiCollectionMicroserviceClient extends MicroserviceClient<IAbiCollectionMicroserviceApi> {
    public AbiCollectionMicroserviceClient() {
        super(IAbiCollectionMicroserviceApi.class, "logicole-abi");
    }

    @Produces
    public IAbiCollectionMicroserviceApi getABiCollectionService() {
        return createClient();
    }
}

