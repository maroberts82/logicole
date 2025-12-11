package logicole.servers.search.business;

import logicole.common.datamodels.search.filter.FilterElement;
import logicole.common.datamodels.search.filter.RequestFilter;
import logicole.common.datamodels.search.request.Aggregation;
import logicole.common.datamodels.search.request.CollapseField;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.datamodels.search.request.SortField;
import logicole.servers.search.filter.EConjunctionOperator;
import logicole.servers.search.filter.FieldValue;
import logicole.servers.search.filter.Filter;

import javax.enterprise.context.RequestScoped;
import java.util.ArrayList;
import java.util.List;

@RequestScoped
public class ElasticSearchBuilder {

    private ElasticSearch search = new ElasticSearch();

    public ElasticSearchBuilder from(String from) {
        if (from != null) {
            search.setFrom(from);
        }
        return this;
    }

    public ElasticSearchBuilder offset(int offset) {
        search.setOffset(offset);
        return this;
    }

    public ElasticSearchBuilder size(int size) {
        search.setSize(size);
        return this;
    }

    public ElasticSearchBuilder queryString(String queryString) {
        search.setQueryString(queryString);
        return this;
    }

    public ElasticSearchBuilder types(List<String> types) {
        if (types != null) {
            search.setTypes(types);
        }
        return this;
    }

    public ElasticSearchBuilder fields(List<String> fields) {
        if (fields != null) {
            search.setFields(fields);
        }
        return this;
    }

    public ElasticSearch build() {
        return search;
    }


    public ElasticSearchBuilder operator(ESearchOperator defaultJoinOperator) {
        if (defaultJoinOperator != null) {
            search.setOperator(defaultJoinOperator);
        }
        return this;
    }

    public ElasticSearchBuilder aggregations(List<Aggregation> aggregations) {
        if (aggregations != null) {
            search.setAggregations(aggregations);
        }
        return this;
    }

    public ElasticSearchBuilder filters(List<RequestFilter> filters) {
        if (filters != null) {
            search.setFilters(buildFilters(filters));
        }
        return this;
    }

    public ElasticSearchBuilder sortFields(List<SortField> sortFields) {
        if (sortFields != null) {
            search.setSortFields(sortFields);
        }
        return this;
    }

    public ElasticSearchBuilder searchWithinResults(List<String> searchWithinResults) {
        if (searchWithinResults != null) {
            search.setSearchWithinResults(searchWithinResults);
        }
        return this;
    }

    public ElasticSearchBuilder numericSearchSortFields(List<String> numericSearchSortFields) {
        if (numericSearchSortFields != null) {
            search.setNumericSearchSortFields(numericSearchSortFields);
        }
        return this;
    }

    public ElasticSearchBuilder responseFields(List<String> responseFields) {
        if (responseFields != null) {
            search.setResponseFields(responseFields);
        }
        return this;
    }

    public ElasticSearchBuilder wholeWordsOnly(boolean wholeWordsOnly) {
        search.setWholeWordsOnly(wholeWordsOnly);
        return this;
    }

    public ElasticSearchBuilder trailingWildcardOnly(boolean trailingWildcardOnly) {
        search.setTrailingWildcardOnly(trailingWildcardOnly);
        return this;
    }

    public ElasticSearchBuilder escapeSpecialCharacters(boolean escapeSpecialCharacters) {
        search.setEscapeSpecialCharacters(escapeSpecialCharacters);
        return this;
    }

    public ElasticSearchBuilder collapseField(CollapseField collapseField) {
        search.setCollapseField(collapseField);
        return this;
    }

    private Filter buildFilter(EConjunctionOperator operator) {
        return new Filter(operator);
    }

    private Filter andFilter() {
        return new Filter(EConjunctionOperator.AND);
    }

    private Filter orFilter() {
        return new Filter(EConjunctionOperator.OR);
    }

    private FieldValue eqFilter(String field, String value) {
        return new FieldValue(field, value);
    }

    private FieldValue dateRangeFilter(String field, String value) {
        return new FieldValue(field, value);
    }

    private List<Filter> buildFilters(List<RequestFilter> requestFilters) {
        List<Filter> retList = new ArrayList<>();

        for (RequestFilter rFilter : requestFilters) {
            String oper = rFilter.operator;
            if (oper != null) {
                Filter filter;
                if (EConjunctionOperator.AND.operatorString.equalsIgnoreCase(oper)) {
                    filter = andFilter();
                } else {
                    filter = orFilter();
                }
                if (!rFilter.fieldValues.isEmpty()) {
                    buildEqualsFilter(filter, rFilter.fieldValues);
                } else if (rFilter.fromDate != null || rFilter.toDate != null) {
                    filter.addDateRangeFilter(rFilter.fromDate, rFilter.toDate);
                } else {
                    filter.addNumericRangeFilter(rFilter.fromValue, rFilter.toValue);
                }
                retList.add(filter);
            }
        }
        return retList;
    }

    private void buildEqualsFilter(Filter filter, List<FilterElement> fieldValues) {
        for (FilterElement entry : fieldValues) {
            filter.add(eqFilter(entry.field, entry.value));
        }
    }
}
