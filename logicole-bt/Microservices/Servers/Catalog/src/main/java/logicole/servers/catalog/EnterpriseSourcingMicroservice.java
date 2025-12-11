package logicole.servers.catalog;


import logicole.apis.catalog.IEnterpriseSourcingMicroserviceApi;
import logicole.common.datamodels.catalog.EnterpriseSourceSummary;
import logicole.common.datamodels.catalog.EnterpriseSourcing;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.servers.servers.Microservice;
import logicole.servers.catalog.business.EnterpriseSourcingManager;


import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class EnterpriseSourcingMicroservice extends Microservice implements IEnterpriseSourcingMicroserviceApi {

    @Inject
    private EnterpriseSourcingManager enterpriseSourcingManager;

    public EnterpriseSourcingMicroservice() {
        super("Catalog Enterprise Sourcing");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = enterpriseSourcingManager;
    }

    @Override
    public EnterpriseSourcing getById(String id) {
        return enterpriseSourcingManager.getById(id);
    }

    @Override
    public List<EnterpriseSourcing> findByIds(List<String> ids) {
        return enterpriseSourcingManager.findByIds(ids);
    }

    @Override
    public EnterpriseSourcing saveEnterpriseSourcing(EnterpriseSourcing enterpriseSourcing) {
        return enterpriseSourcingManager.saveEnterpriseSourcing(enterpriseSourcing);
    }

    @Override
    public SearchResult<EnterpriseSourceSummary> getEnterpriseSourcingSearchResults(SearchInput searchInput) {
        return enterpriseSourcingManager.getEnterpriseSourcingSearchResults(searchInput);
    }

    @Override
    public List<EnterpriseSourcing> getEnterpriseSourcingByItemId(String itemId) {
        return enterpriseSourcingManager.getEnterpriseSourcingByItemId(itemId);
    }
}
