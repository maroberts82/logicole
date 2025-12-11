package logicole.servers.search.business;

import logicole.common.datamodels.search.request.Aggregation;
import logicole.common.datamodels.search.request.CollapseField;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.datamodels.search.request.SortField;
import logicole.common.general.util.string.StringUtil;
import logicole.servers.search.filter.Filter;

import java.util.ArrayList;
import java.util.List;

public class ElasticSearch {
    private String from;
    private int offset = 0;
    private int size = 0;
    private List<String> fields;
    private List<String> types;
    private ESearchOperator operator;
    private String queryString;
    private List<Aggregation> aggregations = new ArrayList<>();
    private List<Filter> filters = new ArrayList<>();
    private List<SortField> sortFields = new ArrayList<>();
    private List<String> searchWithinResults = new ArrayList<>();
    private List<String> numericSearchSortFields = new ArrayList<>();
    private List<String> responseFields = new ArrayList<>();
    private CollapseField collapseField;
    private boolean wholeWordsOnly = false;
    private boolean trailingWildcardOnly = false;
    private boolean escapeSpecialCharacters = false;

    public boolean getWholeWordsOnly() {
        return wholeWordsOnly;
    }

    public void setWholeWordsOnly(boolean wholeWordsOnly) {
        this.wholeWordsOnly = wholeWordsOnly;
    }

    public boolean getTrailingWildcardOnly() {
        return trailingWildcardOnly;
    }

    public void setTrailingWildcardOnly(boolean trailingWildcardOnly) {
        this.trailingWildcardOnly = trailingWildcardOnly;
    }

    public List<String> getSearchWithinResults() {
        return searchWithinResults;
    }

    public void setSearchWithinResults(List<String> searchWithinResults) {
        if (searchWithinResults == null) {
            this.searchWithinResults.clear();
        } else {
            this.searchWithinResults = searchWithinResults;
        }
    }

    public List<String> getNumericSearchSortFields() {
        return numericSearchSortFields;
    }

    public void setNumericSearchSortFields(List<String> numericSearchSortFields) {
        if (numericSearchSortFields == null) {
            this.numericSearchSortFields.clear();
        } else {
            this.numericSearchSortFields = numericSearchSortFields;
        }
    }

    public List<String> getResponseFields() {
        return responseFields;
    }

    public void setResponseFields(List<String> responseFields) {
        this.responseFields = responseFields;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public int getSize() {
        return size;
    }

    public void setSize(int size) {
        this.size = size;
    }

    public List<String> getTypes() {
        return types;
    }

    public void setTypes(List<String> types) {
        this.types = types;
    }

    public ESearchOperator getOperator() {
        return operator;
    }

    public void setOperator(ESearchOperator defaultSearchOperator) {
        this.operator = defaultSearchOperator;
    }

    public String getQueryString() {
        return queryString;
    }

    public void setQueryString(String queryString) {
        this.queryString = queryString;
    }

    public List<String> getFields() {
        return fields;
    }

    public void setFields(List<String> fields) {
        this.fields = fields;
    }

    public int getOffset() {
        return offset;
    }

    public void setOffset(int offset) {
        this.offset = offset;
    }

    public String[] getSource() {
        List<String> source = new ArrayList<>();

        source.add(from);
        source.addAll(types);
        return source.toArray(new String[source.size()]);
    }

    public String getPath() {
        StringBuilder path = new StringBuilder(100);

        path.append("/");

        if (from != null) {
            path.append(from + "/");
        }
        if (types != null && types.size() > 0) {
            path.append(String.join("/", types) + "/");
        }

        path.append("_search");

        return path.toString();
    }

    public void setAggregations(List<Aggregation> aggregations) {
        if (aggregations == null) {
            this.aggregations.clear();
        } else {
            this.aggregations = aggregations;
        }
    }

    public List<Aggregation> getAggregations() {
        return this.aggregations;
    }

    public void setFilters(List<Filter> filters) {
        if (filters == null) {
            this.filters.clear();
        } else {
            this.filters = filters;
        }
    }

    public List<Filter> getFilters() {
        return this.filters;
    }

    public void setSortFields(List<SortField> sortFields) {
        if (sortFields == null) {
            this.sortFields.clear();
        } else {
            this.sortFields = sortFields;
        }
    }

    public List<SortField> getSortFields() {
        return this.sortFields;
    }

    public boolean getEscapeSpecialCharacters() {
        return escapeSpecialCharacters;
    }

    public void setEscapeSpecialCharacters(boolean escapeSpecialCharacters) {
        this.escapeSpecialCharacters = escapeSpecialCharacters;
    }

    public CollapseField getCollapseField() {
        return this.collapseField;
    }

    public void setCollapseField(CollapseField collapseField) {
        if (collapseField != null) {
            this.collapseField = collapseField;
        } else {
            this.collapseField = new CollapseField();
        }
    }
}
