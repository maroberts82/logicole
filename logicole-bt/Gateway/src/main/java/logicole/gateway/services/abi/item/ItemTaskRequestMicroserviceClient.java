package logicole.gateway.services.abi.item;

import logicole.apis.abi.item.IItemTaskRequestMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class ItemTaskRequestMicroserviceClient extends MicroserviceClient<IItemTaskRequestMicroserviceApi> {
    public ItemTaskRequestMicroserviceClient() {
        super(IItemTaskRequestMicroserviceApi.class, "logicole-abi");
    }

    @Produces
    public IItemTaskRequestMicroserviceApi getIItemTaskRequestMicroserviceApi(){
        return createClient();
    }
}
