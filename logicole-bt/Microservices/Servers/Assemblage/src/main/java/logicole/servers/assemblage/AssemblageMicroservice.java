package logicole.servers.assemblage;

import logicole.apis.assemblage.IAssemblageMicroserviceApi;
import logicole.common.datamodels.assemblage.Assemblage;
import logicole.common.datamodels.assemblage.AssemblageBusinessEvent;
import logicole.common.datamodels.assemblage.AssemblageBusinessEventInfo;
import logicole.common.datamodels.assemblage.AssemblageDashboardInfo;
import logicole.common.datamodels.assemblage.AssemblageItem;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblage;
import logicole.common.datamodels.assemblage.AuthoritativeAssemblageProduct;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.servers.servers.Microservice;
import logicole.servers.assemblage.business.AssemblageManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;

@ApplicationScoped
public class AssemblageMicroservice extends Microservice implements IAssemblageMicroserviceApi {

    @Inject
    private AssemblageManager assemblageManager;

    public AssemblageMicroservice() {
        super("Assemblage");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = assemblageManager;
    }

    @Override
    public Assemblage getAssemblageById(String id) {
        return assemblageManager.getAssemblageById(id);
    }

    @Override
    public ESearchEngine getAssemblageSearchEngine() {
        return assemblageManager.getAssemblageSearchEngine();
    }

    @Override
    public SearchResult<Assemblage> getAssemblageSearchResults(SearchInput searchInput, String customerId, String currentNodeName, String currentNodeAncestry) {
        return assemblageManager.getAssemblageSearchResults(searchInput, customerId, currentNodeName, currentNodeAncestry);
    }

    @Override
    public AssemblageDashboardInfo getAssemblageDashboardStats(String currentNodeName, String currentNodeAncestry) {
        return assemblageManager.getAssemblageDashboardStats(currentNodeName, currentNodeAncestry);
    }

    @Override
    public List<AuthoritativeAssemblage> getAuthoritativeAssemblageByIdentifierAndIncrement(String identifier, String increment) {
        return assemblageManager.getAuthoritativeAssemblageByIdentifierAndIncrement(identifier, increment);
    }

    @Override
    public List<Assemblage> getAssemblages(String identifier, String increment, String subAssemblage) {
        return assemblageManager.getAssemblages(identifier, increment, subAssemblage);
    }

    @Override
    public List<Assemblage> getSubAssemblages(String identifier, String increment, String instance) {
        return assemblageManager.getSubAssemblages(identifier, increment, instance);
    }

    @Override
    public ESearchEngine getAuthoritativeAssemblageSearchEngine() {
        return assemblageManager.getAuthoritativeAssemblageSearchEngine();
    }

    @Override
    public SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageSearchResults(SearchInput searchInput, String currentNodeId, String currentNodeAncestry) {
        return assemblageManager.getAuthoritativeAssemblageSearchResults(searchInput, currentNodeId, currentNodeAncestry);
    }

    @Override
    public SearchResult<AuthoritativeAssemblage> getAuthoritativeAssemblageSearchResultsForAssemblageCreate(SearchInput searchInput, String currentNodeId, String currentNodeAncestry) {
        return assemblageManager.getAuthoritativeAssemblageSearchResultsForAssemblageCreate(searchInput, currentNodeId, currentNodeAncestry);
    }

    @Override
    public SearchResult<Assemblage> getAssemblageFundSearchResults(SearchInput searchInput, String currentNodeName, String currentNodeAncestry) {
        return assemblageManager.getAssemblageFundSearchResults(searchInput, currentNodeName, currentNodeAncestry);
    }

    @Override
    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsById(String id) {
        return assemblageManager.getAuthoritativeAssemblageProductsById(id);
    }

    @Override
    public List<AuthoritativeAssemblageProduct> getAuthoritativeAssemblageProductsByProductIdentifier(String productIdentifier)
    {
        return assemblageManager.getAuthoritativeAssemblageProductsByProductIdentifier(productIdentifier);
    }

    @Override
    public List<AuthoritativeAssemblage> getAuthoritativeAssemblagesByKeyFields(List<AuthoritativeAssemblage> assemblagesToSearchFor)
    {
        return assemblageManager.getAuthoritativeAssemblagesByKeyFields(assemblagesToSearchFor);
    }

    @Override
    public List<AssemblageItem> getItemsByAssemblageId(String id) {
        return assemblageManager.getItemsByAssemblageId(id);
    }

    @Override
    public List<AssemblageItem> getItemsByAssemblageItemIds(List<String> ids) {
        return assemblageManager.getItemsByAssemblageItemIds(ids);
    }

    @Override
    public List<AssemblageItem> getAssemblageItemsByItemId(String id) {
        return assemblageManager.getAssemblageItemsByItemId(id);
    }

    @Override
    public float getAssemblageTotalCost(String id) {
        return assemblageManager.getAssemblageTotalCost(id);
    }

    @Override
    public Assemblage addAssemblage(Assemblage assemblage) {
        return assemblageManager.addAssemblage(assemblage);
    }

    @Override
    public int getLastInstanceForIdentifierIncrementSubAssemblage(String identifier, String increment, String subAssemblage) {
        return assemblageManager.getLastInstanceForIdentifierIncrementSubAssemblage(identifier, increment, subAssemblage);
    }

    @Override
    public void deleteAssemblageById(String assemblageId) {
        assemblageManager.deleteAssemblageById(assemblageId);
    }

    @Override
    public Assemblage updateAssemblage(Assemblage assemblage) {
        return assemblageManager.updateAssemblage(assemblage);
    }

    @Override
    public AuthoritativeAssemblage updateAuthoritativeAssemblage(AuthoritativeAssemblage authoritativeAssemblage) {
        return assemblageManager.updateAuthoritativeAssemblage(authoritativeAssemblage);
    }

    @Override
    public AssemblageItem addAssemblageItem(AssemblageItem assemblageItem) {
        return assemblageManager.addAssemblageItem(assemblageItem);
    }

    @Override
    public AssemblageItem updateAssemblageItem(AssemblageItem assemblageItem) {
        return assemblageManager.updateAssemblageItem(assemblageItem);
    }

    @Override
    public void saveEndItems(List<AssemblageItem> assemblageItems) {
        assemblageManager.saveEndItems(assemblageItems);
    }

    @Override
    public List<AssemblageItem> getCurrentEndItems(String id) {
        return assemblageManager.getCurrentEndItems(id);
    }

    @Override
    public void saveSupportItems(List<AssemblageItem> assemblageItems) {
        assemblageManager.saveSupportItems(assemblageItems);
    }

    @Override
    public List<AssemblageItem> getCurrentSupportItems(String id) {
        return assemblageManager.getCurrentSupportItems(id);
    }

    @Override
    public int addAssemblageItems(List<AssemblageItem> assemblageItems) {
        return assemblageManager.addAssemblageItems(assemblageItems);
    }

    @Override
    public int getNewAuthoritativeAssemblageIndicatorDays() {
        return assemblageManager.getNewAuthoritativeAssemblageIndicatorDays();
    }

    @Override
    public List<AuthoritativeAssemblageProduct> getProductsByAuthAssemblageRefIdAndProductId(String authAssemblageRefId, String productIdentifier) {
        return assemblageManager.getProductsByAuthAssemblageRefIdAndProductId(authAssemblageRefId, productIdentifier);
    }

    @Override
    public String getItemCountByAssemblageId(String id) {
        return assemblageManager.getItemCountByAssemblageId(id);
    }

    @Override
    public String getCriticalItemCountByAssemblageId(String id) {
        return assemblageManager.getCriticalItemCountByAssemblageId(id);
    }

    @Override
    public void updateInventoryCycle(Assemblage assemblage) {
        assemblageManager.updateInventoryCycle(assemblage);
    }

    @Override
    public void savePrimeSubItems(List<AssemblageItem> assemblageItems) {
        assemblageManager.savePrimeSubItems(assemblageItems);
    }

    @Override
    public List<AssemblageItem> getAssemblageItemsByPrimeItemId(String id) {
        return assemblageManager.getAssemblageItemsByPrimeItemId(id);
    }

    @Override
    public List<AssemblageItem> getItemsAvailableForPrimeSub(String id) {
        return assemblageManager.getItemsAvailableForPrimeSub(id);
    }

    @Override
    public AssemblageItem getAssemblageItemById(String id) {
        return assemblageManager.getAssemblageItemById(id);
    }

    @Override
    public AssemblageItem updateOnHandQuantity(String assemblageId, String itemId, Integer onHandQuantity) {
        return assemblageManager.updateOnHandQuantity(assemblageId, itemId, onHandQuantity);
    }

    @Override
    public AssemblageBusinessEvent saveBusinessEventHistory(AssemblageBusinessEventInfo assemblageBusinessEventInfo) {
        return assemblageManager.saveBusinessEventHistory(assemblageBusinessEventInfo);
    }

    @Override
    public void saveBusinessEventsHistory(List<AssemblageBusinessEventInfo> assemblageBusinessEventInfo) {
        assemblageManager.saveBusinessEventsHistory(assemblageBusinessEventInfo);
    }

    @Override
    public List<AssemblageItem> getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId(String assemblageId, String customerItemId, String enterpriseProductId) {
        return assemblageManager.getAssemblageItemByAssemblageIdAndCustomerItemIdAndEnterpriseProductId(assemblageId, customerItemId, enterpriseProductId);
    }

    @Override
    public void deleteAssemblageItem(AssemblageItem assemblageItem) {
        assemblageManager.deleteAssemblageItem(assemblageItem);
    }

    @Override
    public void deleteAssemblages(List<Assemblage> assemblages) {
        assemblageManager.deleteAssemblages(assemblages);
    }

    @Override
    public List<AssemblageItem> getItemsByAssemblageIds(List<String> assemblageIds) {
        return assemblageManager.getItemsByAssemblageIds(assemblageIds);
    }
}
