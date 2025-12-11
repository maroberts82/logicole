package logicole.servers.finance.business.processor;


import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.request.RequestGroup;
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
public class NSalesSubtractTest  extends ProcessorTestBase  {


    @Mock
    private FinanceOutputFactory factory;
    private NSalesSubtract spy;

    @InjectMocks
    private NSalesSubtract mockProcessor;

    @Mock
    RequestGroup requestGroup;



    @Before
    public void setup() {

        super.setup();
        spy = spy(mockProcessor);
    }

    @Test
    public void subtractZero() {
        MonetaryValue currVal = new MonetaryValue();
        doReturn(currVal).when(spy).getCurrentValue(new MonetaryValue(0d));
        item.catalog.price = new MonetaryValue(5d);
        item.quantity = 4;
        MonetaryValue expected = new MonetaryValue(-20);
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories, item, null);

        verify(spy, times(2)).getCurrentValue(new MonetaryValue(0d));
        assertTrue(expected.compareTo(bal.nSales) == 0 );
        assertTrue(expected.compareTo(bal.total) == 0);

    }

    @Test
    public void subtractPos() {
        MonetaryValue currVal = new MonetaryValue(25);
        doReturn(currVal).when(spy).getCurrentValue(new MonetaryValue(25d));
        bal.nSales = new MonetaryValue(25d);
        bal.total = new MonetaryValue(25d);
        item.catalog.price = new MonetaryValue(5d);
        item.quantity = 4;
        MonetaryValue expected = new MonetaryValue(5);
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories, item, null);

        verify(spy, times(2)).getCurrentValue(new MonetaryValue(25d));
        assertTrue(expected.compareTo(bal.nSales) == 0 );
        assertTrue(expected.compareTo(bal.total) == 0);
    }

}