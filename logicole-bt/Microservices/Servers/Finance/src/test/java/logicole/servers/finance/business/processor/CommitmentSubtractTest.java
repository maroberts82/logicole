package logicole.servers.finance.business.processor;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.servers.finance.business.output.FinanceOutputFactory;
import logicole.servers.finance.business.utils.FundingNodeUtils;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CommitmentSubtractTest extends ProcessorTestBase {

    @Mock
    private FinanceOutputFactory factory;
    private CommitmentSubtract spy;
    @Spy
    private FundingNodeUtils fundingNodeUtils;
    @InjectMocks
    private CommitmentSubtract mockProcessor;
    private CommodityCodeRef commodityCodeRef = new CommodityCodeRef();

    @Before
    public void setup() {
        super.setup();
        spy = spy(mockProcessor);
        commodityCodeRef.id = "1";
    }

    @Test
    public void subtractZero() {
        MonetaryValue currentValue = new MonetaryValue(0);

        doReturn(currentValue).when(spy).getCurrentValue(new MonetaryValue());
        item.amount = new MonetaryValue(5d);
        item.quantity = 4;
        item.commodityCodeRef = commodityCodeRef;
        MonetaryValue expected = new MonetaryValue(-20d);
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories, item, null);

        verify(spy, times(1)).getCurrentValue(new MonetaryValue());
        assertTrue(expected.compareTo(bal.commitments) == 0);
    }

    @Test
    public void subtractPos() {

        MonetaryValue tf =  new MonetaryValue(25d);
        doReturn(tf).when(spy).getCurrentValue(tf);
        bal.commitments = new MonetaryValue(25d);
        bal.total = tf;
        item.commodityCodeRef = commodityCodeRef;
        item.amount = new MonetaryValue(5d);
        item.quantity = 4;
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories, item, null);

        MonetaryValue expected = new MonetaryValue(5);
        verify(spy, times(1)).getCurrentValue(tf);
        assertTrue(expected.compareTo(bal.commitments) == 0);
    }

}
