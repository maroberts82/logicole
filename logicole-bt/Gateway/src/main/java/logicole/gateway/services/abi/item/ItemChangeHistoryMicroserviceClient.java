package logicole.gateway.services.abi.item;

import logicole.apis.abi.item.IItemChangeHistoryMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class ItemChangeHistoryMicroserviceClient extends MicroserviceClient<IItemChangeHistoryMicroserviceApi> {
    public ItemChangeHistoryMicroserviceClient() {
        super(IItemChangeHistoryMicroserviceApi.class, "logicole-abi");
    }

    @Produces
    public IItemChangeHistoryMicroserviceApi getIItemChangeHistoryMicroserviceApi(){
        return createClient();
    }
}
