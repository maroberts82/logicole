package logicole.servers.assemblage;

import logicole.apis.assemblage.IAllowanceMicroserviceApi;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.servers.servers.Microservice;
import logicole.servers.assemblage.business.AllowanceManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class AllowanceMicroservice extends Microservice implements IAllowanceMicroserviceApi {

    @Inject
    private AllowanceManager allowanceManager;

    public AllowanceMicroservice() {
        super("Allowance");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = allowanceManager;
    }

    @Override
    public ESearchEngine getSearchEngine() {
        return allowanceManager.getSearchEngine();
    }

    @Override
    public SearchResult<AssemblageItem> getAssemblagesWithItem(SearchInput searchInput) {
        return allowanceManager.getAssemblagesWithItem(searchInput);
    }

    @Override
    public SearchResult<AssemblageItem> getAssemblagesWithoutItem(SearchInput searchInput) {
        return allowanceManager.getAssemblagesWithoutItem(searchInput);
    }

    @Override
    public AssemblageItem getAssemblageItemById(String id) {
        return allowanceManager.getAssemblageItemById(id);
    }

    @Override
    public void updateAssemblageItem(AssemblageItem assemblageItem) {
        allowanceManager.updateAssemblageItem(assemblageItem);
    }

    @Override
    public void deleteAssemblageItem(AssemblageItem assemblageItem) {
        allowanceManager.deleteAssemblageItem(assemblageItem);
    }

    @Override
    public List<AssemblageItem> addAssemblageItems(List<AssemblageItem> assemblageItemsToAdd) {
        return allowanceManager.addAssemblageItems(assemblageItemsToAdd);
    }
}
