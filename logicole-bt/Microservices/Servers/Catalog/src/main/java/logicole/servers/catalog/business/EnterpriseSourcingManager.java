package logicole.servers.catalog.business;

import logicole.common.datamodels.catalog.*;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.catalog.dao.ConfigurationDao;
import logicole.servers.catalog.dao.EnterpriseSourcingDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@ApplicationScoped
public class EnterpriseSourcingManager extends BaseManager {
    @Inject
    private EnterpriseSourcingDao enterpriseSourcingDao;
    @Inject
    private ConfigurationDao configurationDao;
    @Inject
    private SearchHelper searchHelper;

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public EnterpriseSourcing getById(String id) {
        return enterpriseSourcingDao.findById(id);
    }

    public List<EnterpriseSourcing> findByIds(List<String> ids) {
        return enterpriseSourcingDao.findByIds(ids);
    }

    public EnterpriseSourcing saveEnterpriseSourcing(EnterpriseSourcing enterpriseSourcing) {

        EnterpriseSourcing enterpriseSourcingToUpdate = enterpriseSourcingDao.getEnterpriseSourcing(enterpriseSourcing.sellerRef.getId(), enterpriseSourcing.enterpriseProductIdentifier, enterpriseSourcing.packageUnit, enterpriseSourcing.packageQuantity);

        if (enterpriseSourcingToUpdate != null) {
            if (enterpriseSourcing.masterCatalogs.size() > 0) {
                List<MasterCatalogs> masterCatalogsList = enterpriseSourcingToUpdate.masterCatalogs;
                MasterCatalogs masterCatalogs = enterpriseSourcing.masterCatalogs.get(0);
                if (masterCatalogsList.stream().noneMatch(c -> c.mmcProductSourceIdentifier.equals(masterCatalogs.mmcProductSourceIdentifier) && c.mmcProductSourcePriceIdentifier.equals(masterCatalogs.mmcProductSourcePriceIdentifier))) {
                    enterpriseSourcingToUpdate.masterCatalogs.add(enterpriseSourcing.masterCatalogs.get(0));
                }
            }
            enterpriseSourcing.masterCatalogs = enterpriseSourcingToUpdate.masterCatalogs;
            enterpriseSourcing.setId(enterpriseSourcingToUpdate.getId());
        }
        enterpriseSourcingToUpdate = enterpriseSourcingDao.save(enterpriseSourcing);

        return enterpriseSourcingToUpdate;
    }

    public ESearchEngine getItemSearchEngine() {
        // TODO: SHOULD THIS BE itemSourceSearchEngine (renamed to enterpriseSourcingSearchEngine" ???
        return searchHelper.getSearchEngine(Objects.requireNonNull(getConfigValue("itemSearchEngine")));
//        return searchHelper.getSearchEngine(Objects.requireNonNull(getConfigValue("enterpriseSourcingSearchEngine")));
    }

    public SearchResult<EnterpriseSourceSummary> getEnterpriseSourcingSearchResults(SearchInput searchInput) {
        SearchResult<EnterpriseSourceSummary> searchResult = new SearchResult<>();

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue("enterpriseSourcingTextSearchCriteriaFields"));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue("enterpriseSourcingTextSearchFacetCategories"));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue("enterpriseSourcingTextSearchFields"));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue("enterpriseSourcingTextSearchProjectFields"));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue("enterpriseSourcingTextSearchSortFields"));
        int limit = searchHelper.getSearchResultLimit(getConfigValue("searchResultLimit"));
        List<Document> returnDocuments = enterpriseSourcingDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, EnterpriseSourceSummary.class, searchResult);

        return searchResult;
    }

    public List<EnterpriseSourcing> getEnterpriseSourcingByItemId(String itemId) {
        return enterpriseSourcingDao.getEnterpriseSourcingByItemId(itemId);
    }
}
