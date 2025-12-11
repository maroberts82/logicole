package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingNode;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class WBSFundingNodeTargetValidatorTest {

    private WBSFundingNodeTargetValidator validator = new WBSFundingNodeTargetValidator();
    private FundingNode node;

    @Before
    public void setup() {
        node = new FundingNode();
    }

    @Test
    public void targetLessThanTest() {
        node.target = new MonetaryValue(10);
        node.balances.total = new MonetaryValue(15);

        List<String> msgs = validator.validate(node, null);

        Assert.assertNotNull(msgs);
        Assert.assertEquals(1, msgs.size());
    }

    @Test
    public void targetEqualTest() {
        node.target = new MonetaryValue(15);
        node.balances.total = new MonetaryValue(15);

        List<String> msgs = validator.validate(node, null);

        Assert.assertNotNull(msgs);
        Assert.assertEquals(0, msgs.size());
    }

    @Test
    public void targetGreaterThanTest() {
        node.target = new MonetaryValue(25);
        node.balances.total = new MonetaryValue(15);

        List<String> msgs = validator.validate(node, null);

        Assert.assertNotNull(msgs);
        Assert.assertEquals(0, msgs.size());
    }

}
