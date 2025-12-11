package logicole.gateway.services.abi.item;

import logicole.apis.abi.item.IItemCatalogImportDataMicroserviceApi;
import logicole.gateway.rest.MicroserviceClient;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class ItemCatalogImportDataMicroserviceClient extends MicroserviceClient<IItemCatalogImportDataMicroserviceApi> {
    public ItemCatalogImportDataMicroserviceClient() {
        super(IItemCatalogImportDataMicroserviceApi.class, "logicole-abi");
    }

    @Produces
    public IItemCatalogImportDataMicroserviceApi getIItemCatalogDataImportMicroserviceApi(){
        return createClient();
    }
}
