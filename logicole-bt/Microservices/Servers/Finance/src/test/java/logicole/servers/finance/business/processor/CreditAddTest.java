package logicole.servers.finance.business.processor;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.servers.finance.business.output.FinanceOutputFactory;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

@RunWith(MockitoJUnitRunner.class)
public class CreditAddTest extends ProcessorTestBase {

    @Mock
    private FinanceOutputFactory factory;
    @InjectMocks
    private CreditAdd mockProcessor;

    private CreditAdd spy;

    @Before
    public void setup() {
        super.setup();
        spy = spy(mockProcessor);
    }

    @Test
    public void subtractZero() {

        MonetaryValue currentValue = new MonetaryValue(-20);
        doReturn(currentValue).when(spy).getCurrentValue(new MonetaryValue());
        item.catalog.price = new MonetaryValue(5d);
        item.quantity = 4;
        MonetaryValue expected = new MonetaryValue(0);
        MonetaryValue total_expected = new MonetaryValue(0);
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories, item, null);

        verify(spy, times(2)).getCurrentValue(new MonetaryValue());
        assertTrue(expected.compareTo(bal.credits) == 0);
        assertTrue(total_expected.compareTo(bal.total) == 0);
    }

    @Test
    public void subtractPos() {
        MonetaryValue currentValue = new MonetaryValue(25);

        doReturn(currentValue).when(spy).getCurrentValue(new MonetaryValue(25d));
        bal.credits = new MonetaryValue(25d);
        bal.total = new MonetaryValue(25d);
        item.catalog.price = new MonetaryValue(5d);
        item.quantity = 4;
        MonetaryValue expected = new MonetaryValue(45);
        MonetaryValue total_expected = new MonetaryValue(45);
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories, item, null);

        verify(spy, times(2)).getCurrentValue(new MonetaryValue(25d));
        assertTrue(expected.compareTo(bal.credits) == 0);
        assertTrue(total_expected.compareTo(bal.total) == 0);
    }

}
