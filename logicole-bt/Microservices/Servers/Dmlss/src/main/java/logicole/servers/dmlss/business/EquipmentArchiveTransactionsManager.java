package logicole.servers.dmlss.business;

import logicole.common.datamodels.dmlss.SearchInputDmlesInventoryRecord;
import logicole.common.datamodels.dmlss.transactionhistory.EquipmentArchiveTransactions;
import logicole.common.datamodels.dmlss.transactionhistory.LegacyTransactionCode;
import logicole.common.datamodels.dmlss.transactionhistory.TransactionHistorySearchInput;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchCategory;
import logicole.common.datamodels.general.search.SearchCriterion;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.search.DmlesSearchResponse;
import logicole.common.datamodels.search.filter.EFieldValueComparator;
import logicole.common.datamodels.search.filter.FilterElement;
import logicole.common.datamodels.search.filter.RequestFilter;
import logicole.common.datamodels.search.request.Aggregation;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.search.request.DmlesSearchSource;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.general.util.EDateFormat;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.SearchHelper;
import logicole.servers.dmlss.dao.ConfigurationDao;
import logicole.servers.dmlss.dao.EquipmentArchiveTransactionsDao;
import logicole.servers.dmlss.dao.LegacyTransactionCodeDao;
import org.bson.Document;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.text.ParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class EquipmentArchiveTransactionsManager extends BaseManager {
    @Inject
    private EquipmentArchiveTransactionsDao equipmentArchiveTransactionsDao;
    @Inject
    private LegacyTransactionCodeDao legacyTransactionCodeDao;
    @Inject
    private SearchHelper searchHelper;
    @Inject
    private ConfigurationDao configurationDao;

    private static final String CONFIG_SEARCH_ENGINE = "equipmentArchiveTransactionsSearchEngine";
    private static final String CONFIG_SEARCH_CRITERIA = "equipmentArchiveTransactionsSearchCriteriaFields";
    private static final String CONFIG_FACET_CATEGORIES = "equipmentArchiveTransactionsSearchFacetCategories";
    private static final String CONFIG_SEARCH_FIELDS = "equipmentArchiveTransactionsSearchFields";
    private static final String CONFIG_PROJECT_FIELDS = "equipmentArchiveTransactionsSearchProjectFields";
    private static final String CONFIG_SORT_FIELDS = "equipmentArchiveTransactionsSearchSortFields";
    private static final String CONFIG_SEARCH_LIMIT = "equipmentArchiveTransactionsSearchResultLimit";
    private static final String CONFIG_FACET_CARDINALITY_FIELD = "transactionSerial.keyword";

    public DmlesSearchRequest buildFindEquipmentArchiveTransactionBySerial(String transactionSerial, String dodaac, String documentNumber) {
        TransactionHistorySearchInput searchInput = new TransactionHistorySearchInput();
        searchInput.queryString = "";
        searchInput.operator = "and";
        searchInput.filters.add(createRequestFilter("transactionSerial", Arrays.asList(transactionSerial), "and"));
        searchInput.filters.add(createRequestFilter("dodaac", Arrays.asList(dodaac), "and"));
        searchInput.filters.add(createRequestFilter("documentNumber", Arrays.asList(documentNumber), "and"));
        DmlesSearchRequest searchRequest = buildEquipmentArchiveTransactionsESSearchRequest(searchInput, true);
        searchRequest.resultSetSize = 5000;
        return searchRequest;
    }

    public SearchResult<EquipmentArchiveTransactions> getSearchResults(SearchInput searchInput) {
        SearchResult<EquipmentArchiveTransactions> searchResult = new SearchResult<>();

        Map<String, SearchCategory> criteriaMap = searchHelper.getSearchCategoryMap(getConfigValue(CONFIG_SEARCH_CRITERIA));
        Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue(CONFIG_FACET_CATEGORIES));
        List<String> textSearchFields = searchHelper.getSearchConfigValue(getConfigValue(CONFIG_SEARCH_FIELDS));
        List<String> projection = searchHelper.getSearchConfigValue(getConfigValue(CONFIG_PROJECT_FIELDS));
        List<String> sort = searchHelper.getSearchConfigValue(getConfigValue(CONFIG_SORT_FIELDS));
        searchResult.limit = searchHelper.getSearchResultLimit(getConfigValue(CONFIG_SEARCH_LIMIT));

        List<Document> returnDocuments = equipmentArchiveTransactionsDao.aggregateSearch(searchInput, textSearchFields, criteriaMap, facetCategoryMap, projection, searchResult.limit, sort);
        searchHelper.parseSearchResult(returnDocuments, facetCategoryMap, EquipmentArchiveTransactions.class, searchResult);

        return searchResult;
    }

    public ESearchEngine getSearchEngine() {
        return searchHelper.getSearchEngine(getConfigValue(CONFIG_SEARCH_ENGINE));
    }

    private String getConfigValue(String name) {
        Configuration config = configurationDao.getConfigProperty(name);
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

    public DmlesSearchRequest buildEquipmentArchiveTransactionsESSearchRequest(TransactionHistorySearchInput searchInput, boolean projectAll) {
        DmlesSearchRequest searchRequest = new DmlesSearchRequest();

        if (searchInput != null) {
            Map<String, SearchCategory> facetCategoryMap = searchHelper.getSearchCategoryMap(getConfigValue(CONFIG_FACET_CATEGORIES));

            searchRequest.queryString = searchInput.queryString;
            searchHelper.populateFilterFieldUsingCategoryName(searchInput.filters, facetCategoryMap);
            searchRequest.filters = searchInput.filters;
            searchRequest.searchWithinResults = searchInput.searchWithinResults;
            if (!projectAll) {
                searchRequest.responseFields = searchHelper.getSearchConfigValue(getConfigValue(CONFIG_PROJECT_FIELDS));
                searchRequest.collapseField.fieldName = "transactionSerial";
                searchRequest.collapseField.innerHitsName = "ecnList";
                searchRequest.resultSetSize = searchHelper.getSearchResultLimit(getConfigValue(CONFIG_SEARCH_LIMIT));
            }
            searchRequest.aggregations = searchHelper.createElasticAggregations(facetCategoryMap, 5000);
            setFacetCardinalityField(searchRequest.aggregations);
            searchRequest.source = new DmlesSearchSource("equipmentlegacy");
            searchRequest.searchFields = searchHelper.getSearchConfigValue(getConfigValue(CONFIG_SEARCH_FIELDS));
            searchRequest.sortFields = searchHelper.createElasticSortFields(searchHelper.getSearchConfigValue(getConfigValue(CONFIG_SORT_FIELDS)));
            searchRequest.searchOperator = ESearchOperator.AND;
            searchRequest.wholeWordsOnly = false;
            searchRequest.trailingWildcardOnly = true;
            searchRequest.escapeSpecialCharacters = false;
            searchRequest.resultSetOffset = 0;
        }

        return searchRequest;
    }

    private void setFacetCardinalityField(List<Aggregation> aggregations) {
        aggregations.forEach(agg -> agg.setCardinalityField(CONFIG_FACET_CARDINALITY_FIELD));
    }

    private RequestFilter createRequestFilter(String field, List<String> values, String operator) {
        RequestFilter filter = new RequestFilter();
        filter.operator = operator;
        filter.fieldValues = new ArrayList<>();
        for (String value : values) {
            FilterElement filterElement = new FilterElement();
            filterElement.field = field;
            filterElement.value = value;
            filter.fieldValues.add(filterElement);
        }
        return filter;
    }
}
