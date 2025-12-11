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
public class SurchargeSubtractTest extends ProcessorTestBase {

    @Mock
    private FinanceOutputFactory factory;
    private SurchargeSubtract spy;
    @InjectMocks
    private SurchargeSubtract mockProcessor;

    @Before
    public void setup() {
        super.setup();
        spy = spy(mockProcessor);
    }

    @Test
    public void subtractZero() {
        MonetaryValue currValue = new MonetaryValue(0);
        doReturn(currValue).when(spy).getCurrentValue(currValue);
        item.catalog.price = new MonetaryValue(5d);
        item.quantity = 4;
        MonetaryValue expected = new MonetaryValue(-20);
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories, item, null);

        verify(spy, times(2)).getCurrentValue(new MonetaryValue());
        assertTrue(expected.compareTo(bal.surcharges) == 0 );
        assertTrue(expected.compareTo(bal.total) == 0);
    }

    @Test
    public void subtractPos() {

        MonetaryValue currValue = new MonetaryValue(25);
        doReturn(currValue).when(spy).getCurrentValue(currValue);

        bal.surcharges = new MonetaryValue(25d);
        bal.total = new MonetaryValue(25d);
        item.catalog.price = new MonetaryValue(5d);
        item.quantity = 4;
        MonetaryValue expected = new MonetaryValue(5);
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories,item, null);

        verify(spy, times(2)).getCurrentValue(new MonetaryValue(25d));
        assertTrue(expected.compareTo(bal.surcharges) == 0 );
        assertTrue(expected.compareTo(bal.total) == 0);
    }

//    @Test
//    public void generateOutputTest() {
//        RequestGroup requestGroup = mock(RequestGroup.class);
//        FinanceItem item = mock(FinanceItem.class);
//
//        spy.generateOutput(requestGroup, item);
//
//        verify(factory).buildSurcharge(requestGroup, item, false, false);
//
//    }
}
