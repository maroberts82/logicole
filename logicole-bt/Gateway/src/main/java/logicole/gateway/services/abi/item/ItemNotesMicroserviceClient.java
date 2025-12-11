package logicole.gateway.services.abi.item;


import logicole.apis.abi.item.IItemNotesMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class ItemNotesMicroserviceClient extends MicroserviceClient<IItemNotesMicroserviceApi> {
    public ItemNotesMicroserviceClient() {
        super(IItemNotesMicroserviceApi.class, "logicole-abi");
    }

    @Produces
    public IItemNotesMicroserviceApi getIItemNotesMicroserviceApi(){
        return createClient();
    }
}
