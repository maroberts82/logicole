package logicole.servers.abi.business;

import logicole.common.datamodels.search.request.Aggregation;
import logicole.servers.abi.business.search.AbiAggregations;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class ABiAggregationsTest {

    @InjectMocks
    protected AbiAggregations abiAggregations;

    @Test
    public void testGetAggregations() {
        abiAggregations.init();
        List<Aggregation> result = abiAggregations.getAggregations();

        Assert.assertNotNull(result);
        Assert.assertTrue(result.size() > 0);
    }
}
