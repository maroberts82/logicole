package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.FundingNodeManager;
import org.bson.types.ObjectId;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class TargetAmountNegativeBalanceValidatorTest {

    @Mock
    private FundingNodeManager fundingNodeManager;
    @InjectMocks
    private TargetAmountNegativeBalanceValidator val;

    private FundingSource fundingSource;

    @Before
    public void setup() {
        fundingSource = new FundingSource();
    }

    @Test
    public void targetAmountNullTest() {

        fundingSource.target = null;

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    @Test
    public void targetAmountZeroTest() {

        fundingSource.target = new MonetaryValue();

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    @Test
    public void targetAmountLessTotalTest() {

        fundingSource._id = ObjectId.get();
        fundingSource.target = new MonetaryValue(10d);
        List<FundingNode> nodes = new ArrayList<>();
        FundingNode node = new FundingNode();
        nodes.add(node);
        node.balances.total = new MonetaryValue(15d);
        Mockito.when(fundingNodeManager.getFundingNodesWithFundingSourceId(ArgumentMatchers.any())).thenReturn(nodes);

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

}
