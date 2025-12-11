package logicole.servers.search.dao;

import logicole.common.datamodels.HealthCheckResult;
import logicole.common.datamodels.HealthCheckResult.EHealthStatus;
import logicole.common.datamodels.search.filter.FilterElement;
import logicole.common.datamodels.search.request.Aggregation;
import logicole.common.datamodels.search.request.CollapseField;
import logicole.common.datamodels.search.request.SortField;
import logicole.common.datamodels.search.util.QueryStringCleanup;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.IOUtil;
import logicole.common.general.util.JSONUtil;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.search.business.ElasticSearch;
import logicole.servers.search.business.ElasticSearchBuilder;
import logicole.servers.search.datamodels.SearchResults;
import logicole.servers.search.filter.EFilterType;
import logicole.servers.search.filter.FieldValue;
import logicole.servers.search.filter.Filter;
import org.apache.http.HttpEntity;
import org.apache.http.entity.ContentType;
import org.apache.http.nio.entity.NStringEntity;
import org.elasticsearch.client.Response;
import org.elasticsearch.client.RestClient;
import org.elasticsearch.common.xcontent.XContentBuilder;
import org.elasticsearch.common.xcontent.json.JsonXContent;

import javax.annotation.PreDestroy;
import javax.enterprise.context.Dependent;
import javax.inject.Inject;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static java.util.Collections.singletonMap;

@Dependent
public class ElasticSearchRestDao {

    private static final String MUST = "must";
    private static final String KEYWORD = ".keyword";
    private static final String QUERY = "query";
    private static final String TERM = "term";
    private static final String ELASTIC_ID = "_id";

    @Inject
    private ILogger log;
    @Inject
    private RestClient client;
    @Inject
    private JSONUtil jsonUtil;
    @Inject
    private IOUtil ioUtil;
    @Inject
    private QueryStringCleanup queryStringCleanup;

    @PreDestroy
    public void cleanUp() {
        try {
            client.close();
        } catch (IOException e) {
            this.log.error("Error closing client", e);
        }
    }

    public SearchResults getSearchResults(ElasticSearch search) throws IOException, ApplicationException {
        XContentBuilder source = JsonXContent.contentBuilder();
        source.startObject()
                .field("size", search.getSize())
                .field("from", search.getOffset());

        buildResponseFields(source, search);
        buildSort(source, search);
        buildQuery(source, search);
        buildCollapse(source, search);

        List<Aggregation> aggs = search.getAggregations();
        boolean isDistinctAggregation = false;
        if (!aggs.isEmpty()) {
            for (Aggregation agg : aggs) {
                if (!StringUtil.isEmptyOrNull(agg.cardinalityField)) {
                    isDistinctAggregation = true;
                    break;
                }
            }
        }
        if (isDistinctAggregation) {
            buildDistinctAggregations(source, search);
        } else {
            buildAggregations(source, search);
        }

        source.endObject();
        source.close();

        SearchResults searchResponse;
        try {
            String sourceString = source.string();
            log.info("********** ES query getSource " + sourceString);
            HttpEntity payload = new NStringEntity(sourceString, ContentType.APPLICATION_JSON);
            log.info("********** ES client.performRequest start");
            log.info("********** ES client.performRequest getPath" + search.getPath());
            Response restResponse = client.performRequest("POST", search.getPath(), Collections.emptyMap(), payload);
            log.info("********** ES client.performRequest done");
            String entity = ioUtil.toStringFromInputStream(restResponse.getEntity().getContent());
            log.info("********** ES entity: " + entity);
            searchResponse = jsonUtil.deserialize(entity, SearchResults.class);
        } catch (Exception e) {
            boolean bucketError = suppressedContains(e, "buckets");
            if (bucketError) {
                throw new ApplicationException("Too many results. Please narrow search.");
            } else {
                log.error("********** Cannot perform ES query: " + e.getMessage());
                throw new FatalProcessingException("**** Cannot perform ES query: ", e);
            }
        }
        return searchResponse;
    }

    boolean suppressedContains(Throwable throwable, String value) {
        boolean found = false;
        for (Throwable t : throwable.getSuppressed()) {
            if (!found && t != null && t.getMessage() != null) {
                if (t.getMessage().contains(value)) {
                    found = true;
                    break;
                } else {
                    found = suppressedContains(t, value);
                }
            }
        }
        return found;
    }
    private void buildResponseFields(XContentBuilder source, ElasticSearch search) throws IOException {
        if (search.getResponseFields() != null && !search.getResponseFields().isEmpty()) {
            List<String> fields = new ArrayList<>(search.getResponseFields().size());
            fields.addAll(search.getResponseFields());
            source.field("_source", fields);
        }
    }

    void buildSort(XContentBuilder source, ElasticSearch search) throws IOException {
        source.field("sort").startArray();
        List<SortField> sortFields = search.getSortFields();
        for (SortField sortField : sortFields) {
            String fieldName = checkForNumericField(sortField.fieldName, search.getNumericSearchSortFields());
            source.startObject().field(fieldName, sortField.sortOrder).endObject();
        }
        source.value("_score");
        source.endArray();
    }

    private String checkForNumericField(String fieldName, List<String> numericSearchSortFields) {
        String retVal;
        if (numericSearchSortFields.contains(fieldName)) {
            retVal = fieldName;
        } else {
            retVal = fieldName + KEYWORD;
        }
        return retVal;
    }

    void buildQuery(XContentBuilder source, ElasticSearch search) throws IOException {
        source.field(QUERY).startObject();

        if (isQueryByUnderscoreId(search)) {
            source.field(TERM, singletonMap(ELASTIC_ID, search.getQueryString()));
            source.endObject();
        } else {
            source.field("bool").startObject();
            if (isFilterOnlyString(search)) {
                buildFilters(source, search);
            } else {
                buildUserQuery(source, search);
                buildFilters(source, search);
            }
            source.endObject().endObject();
        }
    }

    private boolean isQueryByUnderscoreId(ElasticSearch search) {
        boolean retVal = false;

        if (search.getFields().size() == 1 && StringUtil.safeEqualsIgnoreCase(search.getFields().get(0), ELASTIC_ID)) {
            retVal = true;
        }

        return retVal;
    }

    void buildCollapse(XContentBuilder source, ElasticSearch search) throws IOException {
        CollapseField collapseField = search.getCollapseField();
        if (collapseField != null && !StringUtil.isEmptyOrNull(collapseField.fieldName)) {
            source.field("collapse").startObject();
            source.field("field", collapseField.fieldName + KEYWORD);
            if (!StringUtil.isEmptyOrNull(collapseField.innerHitsName)) {
                source.field("inner_hits").startObject()
                        .field("name", collapseField.innerHitsName)
                        .endObject();
            }
            source.endObject();
        }
    }

    private void buildUserQuery(XContentBuilder source, ElasticSearch search) throws IOException {
        String actualQueryString;
        String alteredSearchQuery;
        String searchQuery = search.getQueryString();
        if (searchQuery == null || searchQuery.equals("")) {
            actualQueryString = "*";
        } else {
            if (search.getEscapeSpecialCharacters()) {
                alteredSearchQuery = queryStringCleanup.escapeQueryString(searchQuery);
            } else {
                alteredSearchQuery = queryStringCleanup.cleanQueryString(searchQuery);
            }
            if (search.getWholeWordsOnly()) {
                actualQueryString = alteredSearchQuery;
            } else {
                if (search.getTrailingWildcardOnly()) {
                    actualQueryString = queryStringCleanup.addTrailingWildcard(alteredSearchQuery);
                } else {
                    actualQueryString = queryStringCleanup.addWildcard(alteredSearchQuery);
                }
            }
        }

        source.startArray(MUST)
                .startObject()
                .startObject("query_string")
                .field(QUERY, actualQueryString)
                .field("fields", search.getFields());

        String oper;
        if (search.getOperator() == null) {
            oper = "or";
        } else {
            oper = search.getOperator().operatorString;
        }
        source.field("default_operator", oper);
        source.endObject().endObject();

        buildSearchWithinResults(source, search);
        source.endArray();
    }

    private void buildSearchWithinResults(XContentBuilder source, ElasticSearch search) throws IOException {
        List<String> swr = search.getSearchWithinResults();
        if (!swr.isEmpty()) {
            String additionalQuery = String.join(" ", swr);
            String searchQuery = " " + queryStringCleanup.addWildcard(additionalQuery);

            source.startObject()
                    .startObject("query_string")
                    .field(QUERY, searchQuery)
                    .field("fields", search.getFields());

            source.field("default_operator", search.getOperator().name());
            source.endObject().endObject();
        }
    }

    private boolean isFilterOnlyString(ElasticSearch search) {
        boolean retval = false;
        if (isEmptyQuery(search) && !search.getFilters().isEmpty() && search.getSearchWithinResults().isEmpty()) {
            retval = true;
        }
        return retval;
    }

    private boolean isEmptyQuery(ElasticSearch search) {
        String qString = search.getQueryString();
        boolean retval = false;
        if ((qString == null || qString.trim().length() == 0 || qString.contains("noResults"))
                && search.getSearchWithinResults().isEmpty()) {
            retval = true;
        }
        return retval;
    }

    void buildAggregations(XContentBuilder source, ElasticSearch search) throws IOException {
        List<Aggregation> aggs = search.getAggregations();
        if (!aggs.isEmpty()) {
            source.startObject("aggs");

            for (Aggregation agg : aggs) {
                String order;
                if ("desc".equalsIgnoreCase(agg.order)) {
                    order = "desc";
                } else {
                    order = "asc";
                }

                String fieldName = checkForNumericField(agg.field, search.getNumericSearchSortFields());

                source.startObject(agg.name)
                        .startObject("terms")
                        .field("field", fieldName)
                        .field("size", agg.size)
                        .field("order")
                        .startObject().field("_key", order).endObject()
                        .endObject()
                        .endObject();
            }
            source.endObject();
        }
    }

    void buildDistinctAggregations(XContentBuilder source, ElasticSearch search) throws IOException {
        List<Aggregation> aggs = search.getAggregations();
        if (!aggs.isEmpty()) {
            source.startObject("aggs");

            for (Aggregation agg : aggs) {
                String order;
                if ("desc".equalsIgnoreCase(agg.order)) {
                    order = "desc";
                } else {
                    order = "asc";
                }

                String fieldName = checkForNumericField(agg.field, search.getNumericSearchSortFields());

                source.startObject(agg.name)
                        .startObject("terms")
                        .field("field", fieldName)
                        .field("size", agg.size)
                        .field("order")
                        .startObject().field("_key", order).endObject()
                        .endObject()
                        .startObject("aggs")
                            .startObject("distinctCount")
                                .startObject("cardinality")
                                    .field("field", agg.cardinalityField)
                                .endObject()
                            .endObject()
                        .endObject()
                        .endObject();
            }
            source.endObject();
        }
    }

    private void buildFilters(XContentBuilder source, ElasticSearch search) throws IOException {
        List<Filter> filters = search.getFilters();
        if (!filters.isEmpty()) {
            source.startObject("filter").startObject("bool").startArray("must");

            for (Filter filter : filters) {
                if (filter.getFilterType() == null || EFilterType.EQUALS.equals(filter.getFilterType())) {
                    buildTermFilters(source, search, filter);
                } else if (EFilterType.DATE_RANGE.equals(filter.getFilterType())) {
                    buildDateRangeFilter(source, filter);
                } else if (EFilterType.NUMERIC_RANGE.equals(filter.getFilterType())) {
                    buildNumericRangeFilter(source, filter);
                }
            }

            source.endArray().endObject().endObject();
        }
    }

    private void buildTermFilters(XContentBuilder source, ElasticSearch search, Filter filter) throws IOException {
        Map<String, List<String>> consolidatedFieldValues = getConsolidatedFieldValues(filter, search);

        for (Map.Entry<String, List<String>> entry : consolidatedFieldValues.entrySet()) {
            List<String> values = entry.getValue();
            if (values.size() == 1) {
                String val = values.get(0);
                source.startObject().field("term", singletonMap(entry.getKey(), val)).endObject();
            } else {
                source.startObject().field("terms", singletonMap(entry.getKey(), values)).endObject();
            }
        }
    }

    private Map<String, List<String>> getConsolidatedFieldValues(Filter filter, ElasticSearch search) {
        Map<String, List<String>> map = new HashMap<>();

        for (FieldValue fieldValue : filter) {
            String field = checkForNumericField(fieldValue.getField(), search.getNumericSearchSortFields());
            if (map.containsKey(field)) {
                map.get(field).add(fieldValue.getValue());
            } else {
                List<String> list = new ArrayList<>();
                list.add(fieldValue.getValue());
                map.put(field, list);
            }
        }

        return map;
    }

    private void buildDateRangeFilter(XContentBuilder source, Filter filter) throws IOException {
        source.startObject().field("range").startObject();
        addDateRange(source, filter.getFromDate(), filter.getToDate());
        source.endObject().endObject();
    }

    private void buildNumericRangeFilter(XContentBuilder source, Filter filter) throws IOException {
        source.startObject().field("range").startObject();
        addNumericRange(source, filter.getFromNumericRange(), filter.getToNumericRange());
        source.endObject().endObject();
    }

    private void addNumericRange(XContentBuilder source, FilterElement fromNumeric, FilterElement toNumeric) throws IOException {
        boolean fieldStarted = false;
        if (fromNumeric != null) {
            fieldStarted = true;
            source.startObject(fromNumeric.field).field(fromNumeric.operator.toString(), fromNumeric.numericValue);
        }
        if (toNumeric != null) {
            if (!fieldStarted) {
                source.startObject(toNumeric.field);
            }
            source.field(toNumeric.operator.toString(), toNumeric.numericValue);
        }
        source.endObject();
    }

    private void addDateRange(XContentBuilder source, FilterElement fromDate, FilterElement toDate) throws IOException {
        if (fromDate != null && toDate != null) {
            source.startObject(fromDate.field).field(fromDate.operator.toString(), fromDate.dateValue);
            source.field(toDate.operator.toString(), toDate.dateValue);
            source.endObject();
        } else {
            if (fromDate != null) {
                source.startObject(fromDate.field).field(fromDate.operator.toString(), fromDate.dateValue).endObject();
            } else if (toDate != null) {
                source.startObject(toDate.field).field(toDate.operator.toString(), toDate.dateValue).endObject();
            }
        }
    }

    public HealthCheckResult checkHealth() {
        HealthCheckResult result = new HealthCheckResult("ElasticSearch", "Database", EHealthStatus.Good, EHealthStatus.Good);
        try {
            List<String> fieldList = Arrays.asList("_searchall", "_searchitemnumbers");
            ElasticSearchBuilder builder = new ElasticSearchBuilder();
            ElasticSearch elasticSearch = builder.from("abicatalog")
                    .queryString("Table")
                    .size(1)
                    .fields(fieldList)
                    .build();

            SearchResults searchResults = getSearchResults(elasticSearch);
        }catch(Exception e){
            result = new HealthCheckResult("ElasticSearch", "Database", EHealthStatus.Failed, EHealthStatus.Failed);
        }
        return result;
    }}
