package logicole.servers.search.business;


import logicole.common.datamodels.search.request.Aggregation;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.general.logging.ILogger;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import javax.enterprise.inject.Instance;
import java.io.IOException;
import java.util.ArrayList;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class SearchManagerTest {

    @Mock
    private Instance<ISearchProvider> searchProviders;
    @Mock
    private ILogger logger;
    @Mock
    private ElasticSearchProvider searchProvider;

    @InjectMocks
    private SearchManager searchManager;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test
    public void getSearchResultsTestNull() throws Exception {
        DmlesSearchRequest dmlesSearchRequest = null;

        searchManager.getSearchResults(dmlesSearchRequest);
    }

    @Test
    public void getSearchResultsTestNullq() throws Exception {
        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = null;
        dmlesSearchRequest.aggregations = null;

        searchManager.getSearchResults(dmlesSearchRequest);

    }

    @Test
    public void getSearchResultsTest() throws Exception {
        String response = "";

        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = "q";
        dmlesSearchRequest.aggregations = null;

        when(searchProvider.getSearchResults(any(DmlesSearchRequest.class))).thenReturn(response);

        searchManager.getSearchResults(dmlesSearchRequest);

        verify(searchProvider, times(1)).getSearchResults(any(DmlesSearchRequest.class));
        verify(logger, times(0)).error(anyString(), any(IOException.class));
    }

    @Test
    public void getSearchResultsTestAgg() throws Exception {
        String response = "";

        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = null;
        dmlesSearchRequest.aggregations = new ArrayList<>();
        dmlesSearchRequest.searchOperator = null;

        when(searchProvider.getSearchResults(any(DmlesSearchRequest.class))).thenReturn(response);

        searchManager.getSearchResults(dmlesSearchRequest);

        verify(searchProvider, times(1)).getSearchResults(any(DmlesSearchRequest.class));
        verify(logger, times(0)).error(anyString(), any(IOException.class));
    }

    @Test
    public void getSearchResultsTestSetOp() throws Exception {
        String response = "";

        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = "q";
        dmlesSearchRequest.aggregations = new ArrayList<>();
        dmlesSearchRequest.searchOperator = ESearchOperator.OR;

        when(searchProvider.getSearchResults(any(DmlesSearchRequest.class))).thenReturn(response);

        searchManager.getSearchResults(dmlesSearchRequest);

        verify(searchProvider, times(1)).getSearchResults(any(DmlesSearchRequest.class));
        verify(logger, times(0)).error(anyString(), any(IOException.class));
    }

    @Test(expected = IOException.class)
    public void getSearchResultsTestExcept() throws Exception {
        IOException e = new IOException("Test error");

        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = "q";
        dmlesSearchRequest.aggregations = new ArrayList<>();
        dmlesSearchRequest.searchOperator = ESearchOperator.OR;

        when(searchProvider.getSearchResults(any(DmlesSearchRequest.class))).thenThrow(e);

        searchManager.getSearchResults(dmlesSearchRequest);

    }

    @Test
    public void validQueryStringTrueTest() {
        boolean response;
        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = "q";

        response = searchManager.validQueryString(dmlesSearchRequest);

        assertTrue(response);
    }

    @Test
    public void validQueryStringFalseTest() {
        boolean response;
        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = "";

        response = searchManager.validQueryString(dmlesSearchRequest);

        assertFalse(response);
    }

    @Test
    public void validQueryStringNullTest() {
        boolean response;
        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = null;

        response = searchManager.validQueryString(dmlesSearchRequest);

        assertFalse(response);
    }

    @Test
    public void aggregationOnlyQueryTrueTest() {
        boolean response;
        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = null;
        dmlesSearchRequest.aggregations = new ArrayList<>();
        dmlesSearchRequest.aggregations.add(new Aggregation());

        response = searchManager.aggregationOnlyQuery(dmlesSearchRequest);

        assertTrue(response);
    }

    @Test
    public void aggregationOnlyQueryFalseTest() {
        boolean response;
        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = "q";
        dmlesSearchRequest.aggregations = new ArrayList<>();
        dmlesSearchRequest.aggregations.add(new Aggregation());

        response = searchManager.aggregationOnlyQuery(dmlesSearchRequest);

        assertFalse(response);
    }

    @Test
    public void aggregationOnlyQueryFalseNullTest() {
        boolean response;
        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = null;
        dmlesSearchRequest.aggregations = null;

        response = searchManager.aggregationOnlyQuery(dmlesSearchRequest);

        assertFalse(response);
    }

    @Test
    public void aggregationOnlyQueryFalseEmptyTest() {
        boolean response;
        DmlesSearchRequest dmlesSearchRequest = new DmlesSearchRequest();
        dmlesSearchRequest.queryString = null;
        dmlesSearchRequest.aggregations = new ArrayList<>();

        response = searchManager.aggregationOnlyQuery(dmlesSearchRequest);

        assertFalse(response);
    }
}
