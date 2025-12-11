package logicole.servers.dmlss.business;

import logicole.common.datamodels.dmlss.LegacyDmlssHistory;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.dmlss.dao.ConfigurationDao;
import logicole.servers.dmlss.dao.LegacyDmlssHistoryDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class LegacyDmlssHistoryManager extends BaseManager {

    @Inject
    private LegacyDmlssHistoryDao legacyDmlssHistoryDao;
    @Inject
    private ConfigurationDao dmlssConfigurationDao;
    @Inject
    private SearchHelper searchHelper;

    private static final String CONFIG_SEARCH_ENGINE = "legacyDmlssHistorySearchEngine";
    private static final String CONFIG_SEARCH_CRITERIA = "legacyDmlssHistorySearchCriteriaFields";
    private static final String CONFIG_FACET_CATEGORIES = "legacyDmlssHistorySearchFacetCategories";
    private static final String CONFIG_SEARCH_FIELDS = "legacyDmlssHistorySearchFields";
    private static final String CONFIG_PROJECT_FIELDS = "legacyDmlssHistorySearchProjectFields";
    private static final String CONFIG_SORT_FIELDS = "legacyDmlssHistorySearchSortFields";
    private static final String CONFIG_SEARCH_LIMIT = "legacyDmlssHistorySearchResultLimit";

    public LegacyDmlssHistory findById(String id) {
        return legacyDmlssHistoryDao.findById(id);
    }

    public SearchResult<LegacyDmlssHistory> getSearchResults(SearchInput searchInput) {
        SearchResult<LegacyDmlssHistory> searchResult = new SearchResult<>();

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue(CONFIG_SEARCH_CRITERIA));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue(CONFIG_FACET_CATEGORIES));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue(CONFIG_SEARCH_FIELDS));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue(CONFIG_PROJECT_FIELDS));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue(CONFIG_SORT_FIELDS));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue(CONFIG_SEARCH_LIMIT));

        List<Document> returnDocuments = legacyDmlssHistoryDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, LegacyDmlssHistory.class, searchResult);

        return searchResult;
    }

    @Override
    public ESearchEngine getSearchEngine() {
        return searchHelper.getSearchEngine(getConfigValue(CONFIG_SEARCH_ENGINE));
    }

    private String getConfigValue(String name) {
        Configuration config = dmlssConfigurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }
}
