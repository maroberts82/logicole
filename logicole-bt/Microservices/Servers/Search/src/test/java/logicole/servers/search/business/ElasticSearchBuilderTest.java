package logicole.servers.search.business;

import logicole.common.datamodels.search.filter.FilterElement;
import logicole.common.datamodels.search.filter.RequestFilter;
import logicole.common.datamodels.search.request.Aggregation;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.datamodels.search.request.SortField;
import logicole.servers.search.filter.EConjunctionOperator;
import logicole.servers.search.filter.FieldValue;
import logicole.servers.search.filter.Filter;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@RunWith(MockitoJUnitRunner.class)
public class ElasticSearchBuilderTest {
    @Mock
    private ElasticSearch elasticSearch;
    @Mock
    private Filter filter;

    @InjectMocks
    private ElasticSearchBuilder elasticSearchBuilder;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void fromNullTest() {
        elasticSearchBuilder.from(null);

        verify(elasticSearch, times(0)).setFrom(anyString());
    }

    @Test
    public void fromNotNullTest() {
        String from = "Test";

        elasticSearchBuilder.from(from);

        verify(elasticSearch, times(1)).setFrom(from);
    }

    @Test
    public void offsetTest() {
        int offset = 1;

        elasticSearchBuilder.offset(offset);

        verify(elasticSearch, times(1)).setOffset(offset);
    }

    @Test
    public void sizeTest() {
        int size = 1;

        elasticSearchBuilder.size(size);

        verify(elasticSearch, times(1)).setSize(size);
    }

    @Test
    public void queryStringTest() {
        String queryString = "Test";

        elasticSearchBuilder.queryString(queryString);

        verify(elasticSearch, times(1)).setQueryString(queryString);
    }

    @Test
    public void typesNullTest() {
        List<String> types = null;

        elasticSearchBuilder.types(types);

        verify(elasticSearch, times(0)).setTypes(types);
    }

    @Test
    public void typesNotNullTest() {
        List<String> types = new ArrayList<>();
        types.add("Test");

        elasticSearchBuilder.types(types);

        verify(elasticSearch, times(1)).setTypes(types);
    }

    @Test
    public void fieldsNullTest() {
        List<String> fields = null;

        elasticSearchBuilder.fields(fields);

        verify(elasticSearch, times(0)).setFields(fields);
    }

    @Test
    public void fieldsNotNullTest() {
        List<String> fields = new ArrayList<>();
        fields.add("Test");

        elasticSearchBuilder.fields(fields);

        verify(elasticSearch, times(1)).setFields(fields);
    }

    @Test
    public void buildTest() {
        elasticSearchBuilder.build();
    }

    @Test
    public void operatorNullTest() {
        ESearchOperator defaultJoinOperator = null;

        elasticSearchBuilder.operator(defaultJoinOperator);

        verify(elasticSearch, times(0)).setOperator(defaultJoinOperator);
    }

    @Test
    public void operatorNotNullTest() {
        ESearchOperator defaultJoinOperator = ESearchOperator.AND;

        elasticSearchBuilder.operator(defaultJoinOperator);

        verify(elasticSearch, times(1)).setOperator(defaultJoinOperator);
    }

    @Test
    public void aggregationsNullTest() {
        List<Aggregation> aggregations = null;

        elasticSearchBuilder.aggregations(aggregations);

        verify(elasticSearch, times(0)).setAggregations(aggregations);
    }

    @Test
    public void aggregationsNotNullTest() {
        List<Aggregation> aggregations = new ArrayList<>();

        elasticSearchBuilder.aggregations(aggregations);

        verify(elasticSearch, times(1)).setAggregations(aggregations);
    }

    @Test
    public void filtersNullTest() {
        List<RequestFilter> filters = null;
        List<Filter> buildFilters = new ArrayList<>();

        elasticSearchBuilder.filters(filters);

        verify(elasticSearch, times(0)).setFilters(buildFilters);
    }

    @Test
    public void filtersNotNullTest() {
        List<RequestFilter> filters = new ArrayList<>();
        List<Filter> buildFilters = new ArrayList<>();

        elasticSearchBuilder.filters(filters);

        verify(elasticSearch, times(1)).setFilters(buildFilters);
    }

    @Test
    public void sortFieldsNullTest() {
        List<SortField> sortFields = null;

        elasticSearchBuilder.sortFields(sortFields);

        verify(elasticSearch, times(0)).setSortFields(sortFields);
    }

    @Test
    public void sortFieldsNotNullTest() {
        List<SortField> sortFields = new ArrayList<>();

        elasticSearchBuilder.sortFields(sortFields);

        verify(elasticSearch, times(1)).setSortFields(sortFields);
    }

    @Test
    public void searchWithinResultsNullTest() {
        List<String> searchWithinResults = null;

        elasticSearchBuilder.searchWithinResults(searchWithinResults);

        verify(elasticSearch, times(0)).setSearchWithinResults(searchWithinResults);
    }

    @Test
    public void searchWithinResultsNotNullTest() {
        List<String> searchWithinResults = new ArrayList<>();

        elasticSearchBuilder.searchWithinResults(searchWithinResults);

        verify(elasticSearch, times(1)).setSearchWithinResults(searchWithinResults);
    }

    @Test
    public void numericSearchSortFieldsNullTest() {
        List<String> numericSearchSortFields = null;

        elasticSearchBuilder.numericSearchSortFields(numericSearchSortFields);

        verify(elasticSearch, times(0)).setNumericSearchSortFields(numericSearchSortFields);
    }

    @Test
    public void numericSearchSortFieldsNotNullTest() {
        List<String> numericSearchSortFields = new ArrayList<>();

        elasticSearchBuilder.numericSearchSortFields(numericSearchSortFields);

        verify(elasticSearch, times(1)).setNumericSearchSortFields(numericSearchSortFields);
    }

    @Test
    public void responseFieldsNullTest() {
        List<String> responseFields = null;

        elasticSearchBuilder.responseFields(responseFields);

        verify(elasticSearch, times(0)).setResponseFields(responseFields);
    }

    @Test
    public void responseFieldsNotNullTest() {
        List<String> responseFields = new ArrayList<>();

        elasticSearchBuilder.responseFields(responseFields);

        verify(elasticSearch, times(1)).setResponseFields(responseFields);
    }

    @Test
    public void wholeWordsOnlyTest() {
        boolean wholeWordsOnly = true;

        elasticSearchBuilder.wholeWordsOnly(wholeWordsOnly);

        verify(elasticSearch, times(1)).setWholeWordsOnly(wholeWordsOnly);
    }

    @Test
    public void escapeSpecialCharactersTest() {
        boolean escapeSpecialCharacters = true;

        elasticSearchBuilder.escapeSpecialCharacters(escapeSpecialCharacters);

        verify(elasticSearch, times(1)).setEscapeSpecialCharacters(escapeSpecialCharacters);
    }

    @Test
    public void privateBuildFilterTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        EConjunctionOperator operator = EConjunctionOperator.AND;

        Method method = ElasticSearchBuilder.class.getDeclaredMethod("buildFilter", EConjunctionOperator.class);
        method.setAccessible(true);
        method.invoke(elasticSearchBuilder, operator);
    }

    @Test
    public void privateAndFilterTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = ElasticSearchBuilder.class.getDeclaredMethod("andFilter");
        method.setAccessible(true);
        method.invoke(elasticSearchBuilder);
    }

    @Test
    public void privateOrFilterTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        Method method = ElasticSearchBuilder.class.getDeclaredMethod("orFilter");
        method.setAccessible(true);
        method.invoke(elasticSearchBuilder);
    }

    @Test
    public void privateEqFilterTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        String field = "field";
        String value = "value";

        Method method = ElasticSearchBuilder.class.getDeclaredMethod("eqFilter", String.class, String.class);
        method.setAccessible(true);
        method.invoke(elasticSearchBuilder, field, value);
    }

    @Test
    public void privateDateRangeFilterTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        String field = "field";
        String value = "value";

        Method method = ElasticSearchBuilder.class.getDeclaredMethod("dateRangeFilter", String.class, String.class);
        method.setAccessible(true);
        method.invoke(elasticSearchBuilder, field, value);
    }

    @Test
    public void privateBuildFiltersNullTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        List<RequestFilter> requestFilters = new ArrayList<>();
        List<Filter> emptyList = new ArrayList<>();
        RequestFilter requestFilter = new RequestFilter();
        requestFilter.operator = null;
        requestFilters.add(requestFilter);

        Method method = ElasticSearchBuilder.class.getDeclaredMethod("buildFilters", List.class);
        method.setAccessible(true);
        List<Filter> retList = (List<Filter>) method.invoke(elasticSearchBuilder, requestFilters);

        assertEquals(retList, emptyList);
    }

    @Test
    public void privateBuildFiltersAndTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        List<RequestFilter> requestFilters = new ArrayList<>();
        List<Filter> emptyList = new ArrayList<>();
        List<FilterElement> filterElements = new ArrayList<>();
        RequestFilter requestFilter = new RequestFilter();
        requestFilter.operator = "AND";
        FilterElement filterElement = new FilterElement("field", "value");
        filterElements.add(filterElement);
        requestFilter.fieldValues = filterElements;
        requestFilters.add(requestFilter);

        Method method = ElasticSearchBuilder.class.getDeclaredMethod("buildFilters", List.class);
        method.setAccessible(true);
        List<Filter> retList = (List<Filter>) method.invoke(elasticSearchBuilder, requestFilters);

        assertNotEquals(retList, emptyList);
    }

    @Test
    public void privateBuildFiltersOrTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        List<RequestFilter> requestFilters = new ArrayList<>();
        List<Filter> emptyList = new ArrayList<>();
        RequestFilter requestFilter = new RequestFilter();
        requestFilter.operator = "OR";
        requestFilters.add(requestFilter);

        Method method = ElasticSearchBuilder.class.getDeclaredMethod("buildFilters", List.class);
        method.setAccessible(true);
        List<Filter> retList = (List<Filter>) method.invoke(elasticSearchBuilder, requestFilters);

        assertNotEquals(retList, emptyList);
    }

    @Test
    public void privateBuildFiltersDatesTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        List<RequestFilter> requestFilters = new ArrayList<>();
        List<Filter> emptyList = new ArrayList<>();
        RequestFilter requestFilter = new RequestFilter();
        requestFilter.operator = "AND";
        FilterElement fromFilterElement = new FilterElement("date", new Date());
        FilterElement toFilterElement = new FilterElement("date", new Date());
        requestFilter.fromDate = fromFilterElement;
        requestFilter.toDate = toFilterElement;
        requestFilters.add(requestFilter);

        Method method = ElasticSearchBuilder.class.getDeclaredMethod("buildFilters", List.class);
        method.setAccessible(true);
        List<Filter> retList = (List<Filter>) method.invoke(elasticSearchBuilder, requestFilters);

        assertNotEquals(retList, emptyList);
    }

    @Test
    public void privateBuildFiltersDates2Test() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        List<RequestFilter> requestFilters = new ArrayList<>();
        List<Filter> emptyList = new ArrayList<>();
        RequestFilter requestFilter = new RequestFilter();
        requestFilter.operator = "AND";
        FilterElement fromFilterElement = new FilterElement("date", new Date());
        requestFilter.fromDate = fromFilterElement;
        requestFilters.add(requestFilter);

        Method method = ElasticSearchBuilder.class.getDeclaredMethod("buildFilters", List.class);
        method.setAccessible(true);
        List<Filter> retList = (List<Filter>) method.invoke(elasticSearchBuilder, requestFilters);

        assertNotEquals(retList, emptyList);
    }

    @Test
    public void privateBuildFiltersDates3Test() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        List<RequestFilter> requestFilters = new ArrayList<>();
        List<Filter> emptyList = new ArrayList<>();
        RequestFilter requestFilter = new RequestFilter();
        requestFilter.operator = "AND";
        FilterElement toFilterElement = new FilterElement("date", new Date());
        requestFilter.toDate = toFilterElement;
        requestFilters.add(requestFilter);

        Method method = ElasticSearchBuilder.class.getDeclaredMethod("buildFilters", List.class);
        method.setAccessible(true);
        List<Filter> retList = (List<Filter>) method.invoke(elasticSearchBuilder, requestFilters);

        assertNotEquals(retList, emptyList);
    }

    @Test
    public void privateBuildEqualsFilterTest() throws NoSuchMethodException, InvocationTargetException, IllegalAccessException {
        List<FilterElement> fieldValues = new ArrayList<>();
        fieldValues.add(new FilterElement());

        when(filter.add(any(FieldValue.class))).thenReturn(true);

        Method method = ElasticSearchBuilder.class.getDeclaredMethod("buildEqualsFilter", Filter.class, List.class);
        method.setAccessible(true);
        method.invoke(elasticSearchBuilder, filter, fieldValues);

        verify(filter, times(1)).add(any(FieldValue.class));
    }

}
