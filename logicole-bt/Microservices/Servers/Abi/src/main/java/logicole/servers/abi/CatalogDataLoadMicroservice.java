package logicole.servers.abi;

import logicole.apis.abi.ICatalogDataLoadMicroserviceApi;
import logicole.common.datamodels.abi.item.Item;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.CatalogDataLoadManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class CatalogDataLoadMicroservice extends Microservice implements ICatalogDataLoadMicroserviceApi {

    @Inject
    private CatalogDataLoadManager catalogDataLoadManager;

    public CatalogDataLoadMicroservice() {
        super("Catalog Data Load");
    }

    @PostConstruct
    @Override
    protected void postConstruct() {
        manager = catalogDataLoadManager;
    }

    @Override
    public Item updateItem(Item item) {
        return catalogDataLoadManager.updateItem(item);
    }

    @Override
    public void loadBusinesses() {
        catalogDataLoadManager.loadBusinesses();
    }

    @Override
    public void loadSiteBusinesses(List<String> manufacturers) {
        catalogDataLoadManager.loadBusinesses(manufacturers);
    }

    @Override
    public void populateBusinessRefs() {
        catalogDataLoadManager.populateBusinessRefs();
    }

    @Override
    public void processUdrTransactions() {
        catalogDataLoadManager.processUdrTransactions();
    }

}
