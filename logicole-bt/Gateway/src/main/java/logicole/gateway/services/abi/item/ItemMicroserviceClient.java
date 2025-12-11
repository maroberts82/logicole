package logicole.gateway.services.abi.item;

import logicole.apis.abi.item.IItemMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class ItemMicroserviceClient extends MicroserviceClient<IItemMicroserviceApi> {
    public ItemMicroserviceClient(){
        super(IItemMicroserviceApi.class, "logicole-abi");
    }

    @Produces
    public IItemMicroserviceApi getIItemMicroserviceApi() {
        return createClient();
    }

}
