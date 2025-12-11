package logicole.servers.finance.business.validation.fundingnode;

import static org.mockito.Mockito.any;
import static org.mockito.Mockito.when;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.*;
import logicole.servers.finance.business.FundingNodeManager;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class WBSFundingChildTargetValidatorTest {

    @InjectMocks
    @Spy
    private WBSFundingChildTargetValidator validator;

    private FundingNodeChild fundingNode;
    @Mock
    private FundingNodeManager fundingNodeManager;
    @Mock
    private ProcessingBalance processingBalance;

    @Before
    public void setup() {
        fundingNode = new FundingNodeChild();
        processingBalance = new ProcessingBalance();
    }

    @Test
    public void ParentNotFound() {
        String parentId = "1";

        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(null);

        List<String> messages = validator.validate(fundingNode, parentId);

        Assert.assertEquals(1, messages.size());
    }

    @Test
    public void targetLessThanTest() {
        String parentId = "1";
        fundingNode.id = null;
        fundingNode.target = new MonetaryValue(10);
        fundingNode.balances.total = new MonetaryValue(5);
        processingBalance.usableAvailableBalance = new MonetaryValue(15);

        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);

        List<String> msgs = validator.validate(fundingNode, parentId);

        Assert.assertNotNull(msgs);
        Assert.assertEquals(0, msgs.size());
    }

    @Test
    public void targetEqualTest() {
        String parentId = "1";
        fundingNode.id = null;
        fundingNode.target = new MonetaryValue(10);
        fundingNode.balances.total = new MonetaryValue(10);
        processingBalance.usableAvailableBalance = new MonetaryValue(10);

        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);

        List<String> msgs = validator.validate(fundingNode, parentId);

        Assert.assertNotNull(msgs);
        Assert.assertEquals(0, msgs.size());
    }

    @Test
    public void targetGreaterThanTest() {
        String parentId = "1";
        fundingNode.id = null;
        fundingNode.target = new MonetaryValue(10);
        fundingNode.balances.total = new MonetaryValue(15);
        processingBalance.usableAvailableBalance = new MonetaryValue(5);

        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);

        List<String> msgs = validator.validate(fundingNode, parentId);

        Assert.assertNotNull(msgs);
        Assert.assertEquals(2, msgs.size());
    }

    @Test
    public void targetGreaterThanTest_withTarget() {
        String parentId = "1";
        fundingNode.id = "2";
        fundingNode.target = new MonetaryValue(10);
        fundingNode.balances.total = new MonetaryValue(10);
        processingBalance.usableAvailableBalance = new MonetaryValue(5);
        processingBalance.fundingNodeChild = new FundingNodeChild();
        processingBalance.fundingNodeChild.target = new MonetaryValue(5);

        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);

        List<String> msgs = validator.validate(fundingNode, parentId);

        Assert.assertNotNull(msgs);
        Assert.assertEquals(0, msgs.size());
    }

}
