package logicole.servers.search.business;


import logicole.common.datamodels.search.request.Aggregation;
import logicole.common.datamodels.search.request.SortField;
import logicole.servers.search.filter.EConjunctionOperator;
import logicole.servers.search.filter.Filter;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static logicole.common.datamodels.search.request.ESearchOperator.OR;
import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ElasticSearchTest {

    @Mock
    private List<String> searchWithinResults;
    @Mock
    private List<String> numericSearchSortFields;
    @Mock
    private List<Aggregation> aggregations;
    @Mock
    private List<Filter> filters;
    @Mock
    private List<SortField> sortFields;

    @InjectMocks
    private ElasticSearch elasticSearch;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getWholeWordsOnlyTest() {
        elasticSearch.getWholeWordsOnly();
    }

    @Test
    public void setWholeWordsOnlyTest() {
        boolean wholeWordsOnly = true;

        elasticSearch.setWholeWordsOnly(wholeWordsOnly);
    }

    @Test
    public void getSearchWithinResultsTest() {
        elasticSearch.getSearchWithinResults();
    }

    @Test
    public void setSearchWithinResultsNullTest() {
        elasticSearch.setSearchWithinResults(null);

        verify(searchWithinResults, times(1)).clear();
    }

    @Test
    public void setSearchWithinResultsNotNullTest() {
        List<String> swr = new ArrayList<>();
        swr.add("Test");

        elasticSearch.setSearchWithinResults(swr);

        verify(searchWithinResults, times(0)).clear();
    }

    @Test
    public void getNumericSearchSortFieldsTest() {
        elasticSearch.getNumericSearchSortFields();
    }

    @Test
    public void setNumericSearchSortFieldsNullTest() {
        elasticSearch.setNumericSearchSortFields(null);

        verify(numericSearchSortFields, times(1)).clear();
    }

    @Test
    public void setNumericSearchSortFieldsNotNullTest() {
        List<String> nssf = new ArrayList<>();
        nssf.add("Test");

        elasticSearch.setNumericSearchSortFields(nssf);

        verify(numericSearchSortFields, times(0)).clear();
    }

    @Test
    public void getResponseFieldsTest() {
        elasticSearch.getResponseFields();
    }

    @Test
    public void setResponseFieldsTest() {
        List<String> responseFields = new ArrayList<>();

        elasticSearch.setResponseFields(responseFields);
    }

    @Test
    public void getFromTest() {
        elasticSearch.getFrom();
    }

    @Test
    public void setFromTest() {
        String from = "Test";

        elasticSearch.setFrom(from);
    }

    @Test
    public void getSizeTest() {
        elasticSearch.getSize();
    }

    @Test
    public void setSizeTest() {
        int size = 0;

        elasticSearch.setSize(size);
    }

    @Test
    public void getTypesTest() {
        elasticSearch.getTypes();
    }

    @Test
    public void setTypesTest() {
        List<String> types = new ArrayList<>();

        elasticSearch.setTypes(types);
    }

    @Test
    public void getOperatorTest() {
        elasticSearch.getOperator();
    }

    @Test
    public void setOperatorTest() {
        elasticSearch.setOperator(OR);
    }

    @Test
    public void getQueryStringTest() {
        elasticSearch.getQueryString();
    }

    @Test
    public void setQueryStringTest() {
        String queryString = "Test";

        elasticSearch.setQueryString(queryString);
    }

    @Test
    public void getFieldsTest() {
        elasticSearch.getFields();
    }

    @Test
    public void setFieldsTest() {
        List<String> fields = new ArrayList<>();

        elasticSearch.setFields(fields);
    }

    @Test
    public void getOffsetTest() {
        elasticSearch.getOffset();
    }

    @Test
    public void setOffsetTest() {
        int offset = 0;

        elasticSearch.setOffset(offset);
    }

    @Test
    public void getSourceTest() {
        ElasticSearch elasticSearchSpy = Mockito.spy(elasticSearch);

        String from = "from";
        List<String> types = new ArrayList<>();
        elasticSearchSpy.setFrom(from);
        elasticSearchSpy.setTypes(types);

        elasticSearchSpy.getSource();
    }

    @Test
    public void getPathNullBothTest() {
        ElasticSearch elasticSearchSpy = Mockito.spy(elasticSearch);

        elasticSearchSpy.setFrom(null);
        elasticSearchSpy.setTypes(null);

        elasticSearchSpy.getPath();
    }

    @Test
    public void getPathNotNullBothTest() {
        ElasticSearch elasticSearchSpy = Mockito.spy(elasticSearch);

        String from = "from";
        elasticSearchSpy.setFrom(from);
        elasticSearchSpy.setTypes(null);

        elasticSearchSpy.getPath();
    }

    @Test
    public void getPathNotEmptyTest() {
        ElasticSearch elasticSearchSpy = Mockito.spy(elasticSearch);

        String from = "from";
        List<String> types = new ArrayList<>();
        elasticSearchSpy.setFrom(from);
        elasticSearchSpy.setTypes(types);

        elasticSearchSpy.getPath();
    }

    @Test
    public void getPathNotEmptySizeTest() {
        ElasticSearch elasticSearchSpy = Mockito.spy(elasticSearch);

        String from = "from";
        List<String> types = new ArrayList<>();
        types.add("types");
        elasticSearchSpy.setFrom(from);
        elasticSearchSpy.setTypes(types);

        elasticSearchSpy.getPath();
    }

    @Test
    public void setAggregationsNullTest() {
        elasticSearch.setAggregations(null);

        verify(aggregations, times(1)).clear();
    }

    @Test
    public void setAggregationsNotNullTest() {
        List<Aggregation> agg = new ArrayList<>();
        agg.add(new Aggregation());

        elasticSearch.setAggregations(agg);

        verify(aggregations, times(0)).clear();
    }

    @Test
    public void getAggregationsTest() {
        elasticSearch.getAggregations();
    }

    @Test
    public void setFiltersNullTest() {
        elasticSearch.setFilters(null);

        verify(filters, times(1)).clear();
    }

    @Test
    public void setFiltersNotNullTest() {
        List<Filter> filterList = new ArrayList<>();
        filterList.add(new Filter(EConjunctionOperator.OR));

        elasticSearch.setFilters(filterList);

        verify(filters, times(0)).clear();
    }

    @Test
    public void getFiltersTest() {
        elasticSearch.getFilters();
    }

    @Test
    public void setSortFieldsNullTest() {
        elasticSearch.setSortFields(null);

        verify(sortFields, times(1)).clear();
    }

    @Test
    public void setSortFieldsNotNullTest() {
        List<SortField> sortFieldsList = new ArrayList<>();
        sortFieldsList.add(new SortField());

        elasticSearch.setSortFields(sortFieldsList);

        verify(sortFields, times(0)).clear();
    }

    @Test
    public void getSortFieldsTest() {
        elasticSearch.getSortFields();
    }

    @Test
    public void getEscapeSpecialCharactersTest() {
        elasticSearch.getEscapeSpecialCharacters();
    }

    @Test
    public void setEscapeSpecialCharactersTest() {
        boolean escapeSpecialCharacters = true;

        elasticSearch.setEscapeSpecialCharacters(escapeSpecialCharacters);

        assertEquals(elasticSearch.getEscapeSpecialCharacters(), true);
    }

}
