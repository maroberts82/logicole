package logicole.servers.dmlss.business;

import logicole.common.datamodels.dmlss.transactionhistory.LegacyTransactionCode;
import logicole.common.datamodels.dmlss.transactionhistory.TransactionHistorySearchInput;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.search.filter.FilterElement;
import logicole.common.datamodels.search.filter.RequestFilter;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.search.request.DmlesSearchSource;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.dmlss.dao.ConfigurationDao;
import logicole.servers.dmlss.dao.LegacyTransactionCodeDao;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@ApplicationScoped
public class LegacyMaterialManagementHistoryManager extends BaseManager {
    @Inject
    private LegacyTransactionCodeDao legacyTransactionCodeDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private ConfigurationDao dmlssConfigurationDao;

    private static final String CONFIG_SEARCH_ENGINE = "legacyMMHistorySearchEngine";
    private static final String CONFIG_SEARCH_CRITERIA = "legacyMMHistorySearchCriteriaFields";
    private static final String CONFIG_FACET_CATEGORIES = "legacyMMHistorySearchFacetCategories";
    private static final String CONFIG_SEARCH_FIELDS = "legacyMMHistorySearchFields";
    private static final String CONFIG_PROJECT_FIELDS = "legacyMMHistorySearchProjectFields";
    private static final String CONFIG_SORT_FIELDS = "legacyMMHistorySearchSortFields";
    private static final String CONFIG_SEARCH_LIMIT = "legacyMMHistorySearchResultLimit";
    private static final String CONFIG_ELASTIC_INDEX = "legacyMMHistorySearchElasticIndex";
    private static final String ELASTIC_ID_NAME = "_id";

    public DmlesSearchRequest buildMaterielManagementArchiveTransactionsESSearchRequest(
            TransactionHistorySearchInput searchInput,
            boolean projectAll) {

        DmlesSearchRequest searchRequest = new DmlesSearchRequest();

        if (Objects.nonNull(searchInput)) {
            List<Configuration> configurations = dmlssConfigurationDao.getConfigPropertiesByType("legacyMMHistory");
            Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(
                    getConfigValue(configurations, CONFIG_FACET_CATEGORIES));

            searchRequest.queryString = searchInput.queryString;
            searchHelper.populateFilterFieldUsingCategoryName(searchInput.filters, facetCategoryMap);
            searchRequest.filters = searchInput.filters;
            searchRequest.searchWithinResults = searchInput.searchWithinResults;

            if (!projectAll) {
                searchRequest.responseFields = searchHelper.getSearchConfigValue(
                        getConfigValue(configurations, CONFIG_PROJECT_FIELDS));
            }

            searchRequest.aggregations = searchHelper.createElasticAggregations(facetCategoryMap, 5000);
            searchRequest.source = new DmlesSearchSource(getConfigValue(configurations, CONFIG_ELASTIC_INDEX));
            searchRequest.searchFields = searchHelper.getSearchConfigValue(
                    getConfigValue(configurations, CONFIG_SEARCH_FIELDS));
            searchRequest.sortFields = searchHelper.createElasticSortFields(searchHelper.getSearchConfigValue(
                    getConfigValue(configurations, CONFIG_SORT_FIELDS)));
            searchRequest.searchOperator = ESearchOperator.AND;
            searchRequest.wholeWordsOnly = false;
            searchRequest.trailingWildcardOnly = true;
            searchRequest.escapeSpecialCharacters = false;
            searchRequest.resultSetOffset = 0;
            searchRequest.resultSetSize = searchHelper.getSearchResultLimit(
                    getConfigValue(configurations, CONFIG_SEARCH_LIMIT));
        }

        return searchRequest;
    }

    public DmlesSearchRequest buildMaterielManagementArchiveTransactionESSearchRequestForIdSearch(String id) {
        DmlesSearchRequest searchRequest = new DmlesSearchRequest();
        TransactionHistorySearchInput searchInput = new TransactionHistorySearchInput();

        RequestFilter filter = new RequestFilter();
        filter.operator = "or";
        FilterElement element = new FilterElement();
        element.field = ELASTIC_ID_NAME;
        element.value = id;
        filter.fieldValues.add(element);
        searchInput.filters.add(filter);

        searchRequest.queryString = id;
        searchRequest.filters = searchInput.filters;
        searchRequest.searchWithinResults = searchInput.searchWithinResults;

        searchRequest.source = new DmlesSearchSource(getConfigValue(CONFIG_ELASTIC_INDEX));
        searchRequest.searchFields = searchHelper.getSearchConfigValue(ELASTIC_ID_NAME);
        searchRequest.searchOperator = ESearchOperator.AND;
        searchRequest.wholeWordsOnly = false;
        searchRequest.trailingWildcardOnly = true;
        searchRequest.escapeSpecialCharacters = false;
        searchRequest.resultSetOffset = 0;
        searchRequest.resultSetSize = searchHelper.getSearchResultLimit("1");

        return searchRequest;
    }

    @Override
    public ESearchEngine getSearchEngine() {
        return searchHelper.getSearchEngine(getConfigValue(CONFIG_SEARCH_ENGINE));
    }

    private String getConfigValue(List<Configuration> configurations, String searchProperty) {
        String returnValue = "";

        for(Configuration configuration : configurations) {
            if (StringUtil.safeEqualsIgnoreCase(configuration.property, searchProperty)) {
                returnValue = configuration.value;
                break;
            }
        }

        return returnValue;
    }

    private String getConfigValue(String name) {
        Configuration config = dmlssConfigurationDao.getConfigProperty(name);
        if (config != null)
            return config.value;
        else
            return null;
    }

    public LegacyTransactionCode findTransactionCodeByCode(String transactionCode) {
        return legacyTransactionCodeDao.findByCode(transactionCode);
    }

    public List<LegacyTransactionCode> getTransactionCodes() {
        return legacyTransactionCodeDao.getTransactionCodes();
    }
}
