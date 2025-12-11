package logicole.servers.catalog;


import logicole.apis.catalog.ICatalogMicroserviceApi;

import logicole.common.datamodels.catalog.*;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.ItemSearchCriteria;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.servers.servers.Microservice;
import logicole.servers.catalog.business.CatalogManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class CatalogMicroservice extends Microservice implements ICatalogMicroserviceApi {

    @Inject
    private CatalogManager catalogManager;

    public CatalogMicroservice() {
        super("Catalog Customer Item Sourcing");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = catalogManager;
    }

    @Override
    public Catalog getById(String id) {
        return catalogManager.getById(id);
    }

    @Override
    public Catalog saveCatalogRecord(Catalog catalog) {
        return catalogManager.saveCatalogRecord(catalog);
    }

    @Override
    public Catalog updateCatalogRecord(Catalog catalog) {
        return catalogManager.updateCatalogRecord(catalog);
    }

    @Override
    public List<Catalog> saveCatalogRecords(List<Catalog> catalog) {
        return catalogManager.saveCatalogRecords(catalog);
    }

    @Override
    public ESearchEngine getCatalogSearchEngine() {
        return catalogManager.getCatalogSearchEngine();
    }

    @Override
    public SearchResult<CatalogDTO> getCatalogSearchResults(SearchInput searchInput) {
        return catalogManager.getCatalogSearchResults(searchInput);
    }

    @Override
    public SearchResult<CatalogDTO> getScopedCatalogSearchResults(String scope, SearchInput searchInput) {

        return catalogManager.getScopedCatalogSearchResults(scope,searchInput);
    }

    @Override
    public List<Catalog> getPreferredSourcesByEnterpriseProductIdentifier(String buyerId, String enterpriseProductIdentifier) {
        return catalogManager.getPreferredSourcesByEnterpriseProductIdentifier(buyerId, enterpriseProductIdentifier);
    }

    @Override
    public List<Catalog> getRecordsByCustomerItemIdentifier(String buyerId, String itemIdentifier) {
        return catalogManager.getRecordsByCustomerItemIdentifier(buyerId, itemIdentifier);
    }

    @Override
    public List<Catalog> getRecordsByCustomerItemIdentifierOrDescription(String buyerId, String searchText) {
        return catalogManager.getRecordsByCustomerItemIdentifierOrDescription(buyerId, searchText);
    }

    @Override
    public List<Catalog> getAncestryRecordsByCustomerItemIdentifierOrDescription(String buyerId, String searchText) {
        return catalogManager.getAncestryRecordsByCustomerItemIdentifierOrDescription(buyerId, searchText);
    }

    @Override
    public List<Catalog> doesCatalogRecordExist(Catalog catalog) {
        return catalogManager.doesCatalogRecordExist(catalog);
    }

    @Override
    public List<Catalog> getMedicalEquipmentRepairParts(String managedByNodeId) {
        return catalogManager.getMedicalEquipmentRepairParts(managedByNodeId);
    }

    @Override
    public List<Catalog> getDefaultRecordsByEnterpriseProductIdentifier(String buyerId, String enterpriseProductIdentifier){
        return catalogManager.getDefaultRecordsByEnterpriseProductIdentifier(buyerId, enterpriseProductIdentifier);
    }

    @Override
    public CatalogUpdateResult updateLocalItemInformation(CatalogUpdateRequest catalogUpdateRequest) {
        return catalogManager.updateLocalItemInformation(catalogUpdateRequest);
    }

    @Override
    public SearchResult<CatalogDTO> getCatalogSearchResultsForAssemblage(List<String> catalogIds) {
        return catalogManager.getCatalogSearchResultsForAssemblage(catalogIds);
    }

    @Override
    public List<Catalog> getCatalogCommodityResults(String searchText, String siteId) {
        return catalogManager.getCatalogCommodityResults(searchText, siteId);
    }

    @Override
    public List<Catalog> getCatalogProductGroupResults(String searchText, String siteId) {
        return catalogManager.getCatalogProductGroupResults(searchText, siteId);
    }

    @Override
    public List<Catalog> getCatalogProductSubstituteGroupResults(String searchText, String siteId) {
        return catalogManager.getCatalogProductSubstituteGroupResults(searchText, siteId);
    }

    @Override
    public List<Catalog> findCatalogByCriteria(ItemSearchCriteria searchInput) {
        return catalogManager.findCatalogByCriteria(searchInput);
    }

    @Override
    public List<Catalog> getCatalogRecordsByCatalogItemIdentifier(String catalogItemIdentifier, String currentNodeId) {
        return catalogManager.getCatalogRecordsByCatalogItemIdentifier(catalogItemIdentifier,currentNodeId);
    }

    @Override
    public Catalog saveCatalogSourcingRecord(Catalog catalogSourcingRecord) {
        return catalogManager.saveCatalogSourcingRecord(catalogSourcingRecord);
    }

    @Override
    public Integer getCountByCustomer(String itemId) {
        return catalogManager.getCountByCustomer(itemId);
    }

    @Override
    public Map<String, Long> getItemCountByCustomer(List<String> itemIds) {
        return catalogManager.getItemCountByCustomer(itemIds);
    }

    @Override
    public Catalog getCatalogByUniqueKey(String catalogItemIdentifier, String sellerId, String packageUnit, String buyerId) {
        return catalogManager.getCatalogByUniqueKey(catalogItemIdentifier,sellerId,packageUnit,buyerId);
    }

    @Override
    public List<Catalog> getCatalogListByUniqueKey(String catalogItemIdentifier, String packageUnit, String buyerId, List<String> sellerIds ) {
        return catalogManager.getCatalogListByUniqueKey(catalogItemIdentifier, packageUnit, buyerId, sellerIds);
    }

    @Override
    public Catalog getPreferredSourceCatalog(String catalogItemIdentifier, String buyerId) {
        return catalogManager.getPreferredSourceCatalog(catalogItemIdentifier,buyerId);
    }

    @Override
    public Integer getSearchLimit() {
        return catalogManager.getSearchLimit();
    }
}
