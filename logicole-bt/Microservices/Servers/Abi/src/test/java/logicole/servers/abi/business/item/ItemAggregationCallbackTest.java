package logicole.servers.abi.business.item;

import logicole.common.datamodels.general.search.FieldNameValue;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.mockito.Mockito.mock;

@RunWith(MockitoJUnitRunner.class)
public class ItemAggregationCallbackTest {
    @InjectMocks
    private ItemAggregationCallback itemAggregationCallback;

    @Before
    public void before() {
    }

    @Test
    public void testOnBuildingTextSearchForWord() {
        List<FieldNameValue> result = itemAggregationCallback.onBuildingTextSearchForWord("ABC-123-456");
    }
}
