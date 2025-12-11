package logicole.servers.search.business;

import com.fasterxml.jackson.databind.node.ObjectNode;
import logicole.common.general.exception.InvalidDataException;
import logicole.servers.search.datamodels.Hit;
import logicole.servers.search.datamodels.Hits;
import logicole.servers.search.datamodels.HitsTotal;
import logicole.servers.search.datamodels.SearchResults;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class ResponseEntityConverterTest {

    @Mock
    private ObjectNode source;

    @InjectMocks
    private ResponseEntityConverter responseEntityConverter;

    @Before
    public void setUp() {
        MockitoAnnotations.initMocks(this);
    }

    @Test(expected = InvalidDataException.class)
    public void convertTestNull()  {
        SearchResults searchResults = null;

        responseEntityConverter.convert(searchResults, true);
    }

    @Test
    public void convertTest()  {
        SearchResults rre = new SearchResults();
        Hits hits = new Hits();
        hits.total = new HitsTotal();
        Hit hit = new Hit();
        hit._score = new Float(1);
        hit._source = source;
        List<Hit> hitList = new ArrayList<>();
        hitList.add(hit);
        hits.hits = hitList;
        rre.hits = hits;

        responseEntityConverter.convert(rre, true);

        // verify
        verify(source, times(1)).put("_score", hit._score);

    }

}
