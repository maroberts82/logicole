package logicole.gateway.services.abi.item;


import logicole.apis.abi.item.IItemNotesMicroserviceApi;
import logicole.apis.abi.item.IItemUploadMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class ItemUploadMicroserviceClient extends MicroserviceClient<IItemUploadMicroserviceApi> {
    public ItemUploadMicroserviceClient() {
        super(IItemUploadMicroserviceApi.class, "logicole-abi");
    }

    @Produces
    public IItemUploadMicroserviceApi getIItemUploadMicroserviceApi(){
        return createClient();
    }
}
