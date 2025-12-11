package logicole.servers.catalog.business;

import logicole.common.datamodels.general.search.FieldNameValue;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class CatalogAggregationCallbackTest {
    @InjectMocks
    private CatalogAggregationCallback catalogAggregationCallback;

    @Before
    public void before() {
    }

    @Test
    public void testOnBuildingTextSearchForWord() {
        List<FieldNameValue> result = catalogAggregationCallback.onBuildingTextSearchForWord("ABC-123-456");
    }
}
