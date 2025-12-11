package logicole.servers.search.business;


import logicole.common.datamodels.search.DmlesSearchResponse;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.search.request.ESearchOperator;
import logicole.common.general.util.JSONUtil;
import logicole.servers.search.dao.ElasticSearchRestDao;
import logicole.servers.search.datamodels.SearchResults;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.MockitoAnnotations;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class ElasticSearchProviderTest {

    @Mock
    private ElasticSearchRestDao elasticSearchRestDao;
    @Mock
    private ResponseEntityConverter responseEntityConverter;
    @Mock
    private JSONUtil jsonUtil;
    @Mock
    private SearchResults searchResults;
    @Mock
    private DmlesSearchResponse response;
    @Spy
    private ElasticSearchBuilder elasticSearchBuilder;


    @InjectMocks
    private ElasticSearchProvider provider;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = NullPointerException.class)
    public void getSearchResultsObjectNullTest() throws Exception {
        provider.getSearchResultsObject(null);
    }

    @Test
    public void getSearchResultsObjectTest() throws Exception {
        DmlesSearchRequest searchRequest = new DmlesSearchRequest();

        provider.getSearchResultsObject(searchRequest);

        verify(elasticSearchBuilder, times(1)).from(any());
        verify(elasticSearchBuilder, times(1)).fields(any());
        verify(elasticSearchBuilder, times(1)).offset(anyInt());
        verify(elasticSearchBuilder, times(1)).size(anyInt());
        verify(elasticSearchBuilder, times(1)).queryString(any());
        verify(elasticSearchBuilder, times(1)).operator(ESearchOperator.OR);
        verify(elasticSearchBuilder, times(1)).responseFields(any());
        verify(elasticSearchBuilder, times(1)).searchWithinResults(any());
        verify(elasticSearchBuilder, times(1)).numericSearchSortFields(any());
        verify(elasticSearchBuilder, times(1)).sortFields(any());
        verify(elasticSearchBuilder, times(1)).operator(any());
        verify(elasticSearchBuilder, times(1)).types(any());
        verify(elasticSearchBuilder, times(1)).aggregations(any());
        verify(elasticSearchBuilder, times(1)).filters(any());
        verify(elasticSearchBuilder, times(1)).build();
        //verify(esDao, times(1)).getSearchResults(any(ElasticSearch.class));
    }

    @Test
    public void getSearchResultsTest() throws Exception {
        String value = "Test";
        String retValue;
        DmlesSearchRequest searchRequest = new DmlesSearchRequest();
        ElasticSearchProvider spy = Mockito.spy(provider);

        doReturn(searchResults).when(spy).getSearchResultsObject(any(DmlesSearchRequest.class));
        when(responseEntityConverter.convert(any(SearchResults.class), eq(true))).thenReturn(response);
        when(jsonUtil.serialize(any(DmlesSearchResponse.class))).thenReturn(value);

        retValue = spy.getSearchResults(searchRequest);

        verify(spy, times(1)).getSearchResultsObject(any(DmlesSearchRequest.class));
        verify(responseEntityConverter, times(1)).convert(any(SearchResults.class), eq(true));
        verify(jsonUtil, times(1)).serialize(any(DmlesSearchResponse.class));
        assertEquals(retValue, value);
    }

}
