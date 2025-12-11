package logicole.gateway.services.abi.referencedata;

import logicole.apis.abi.referencedata.IBusinessMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class BusinessMicroserviceClient extends MicroserviceClient<IBusinessMicroserviceApi> {
    public BusinessMicroserviceClient() {
        super(IBusinessMicroserviceApi.class, "logicole-abi");
    }

    @Produces
    public IBusinessMicroserviceApi getBusinessService() {
        return createClient();
    }
}