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
public class NSalesAddTest  extends ProcessorTestBase {


    @Mock
    private FinanceOutputFactory factory;
    @InjectMocks
    private NSalesAdd mockProcessor;

    private NSalesAdd spy;

    @Mock
    private RequestGroup requestGroup;



    @Before
    public void setup() {
        super.setup();
        spy = spy(mockProcessor);
    }

    @Test
    public void addZero() {

        MonetaryValue currVal = new MonetaryValue(0);
        doReturn(currVal).when(spy).getCurrentValue(new MonetaryValue());
        item.catalog.price = new MonetaryValue(5d);
        item.quantity = 4;
        MonetaryValue expected = new MonetaryValue(20);
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories,item, null);

        verify(spy, times(2)).getCurrentValue(new MonetaryValue());
        assertTrue(expected.compareTo(bal.nSales) == 0 );
        assertTrue(expected.compareTo(bal.total) == 0);

    }


    @Test
    public void addPos() {

        MonetaryValue currVal = new MonetaryValue(50);
        doReturn(currVal).when(spy).getCurrentValue(currVal);
        bal.total = new MonetaryValue(120d);
        item.catalog.price = new MonetaryValue(25d);
        item.quantity = 2;
        bal.nSales = new MonetaryValue(50d);
        MonetaryValue expected = new MonetaryValue(100);
        MonetaryValue total_expected = new MonetaryValue(170);
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories, item, null);

        verify(spy).getCurrentValue(new MonetaryValue(50d));
        assertTrue(expected.compareTo(bal.nSales) == 0 );
        assertTrue(total_expected.compareTo(bal.total) == 0);
    }





}