package logicole.servers.finance.business.processor;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.output.Obligation;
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
public class ObligationAddTest extends ProcessorTestBase {

    @Mock
    private FinanceOutputFactory factory;
    private ObligationAdd spy;
    @InjectMocks
    private ObligationAdd mockProcessor;

    @Before
    public void setup() {
        super.setup();
        spy = spy(mockProcessor);
        Obligation ob = new Obligation();
    }

    @Test
    public void addZero() {

        MonetaryValue currValue = new MonetaryValue(0);
        doReturn(currValue).when(spy).getCurrentValue(new MonetaryValue());
        item.catalog.price = new MonetaryValue(5d);
        item.quantity = 4;
        MonetaryValue expected = new MonetaryValue(20);
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories,item, null);

        verify(spy, times(2)).getCurrentValue(new MonetaryValue());
        assertTrue(expected.compareTo(bal.obligations) == 0 );
        assertTrue(expected.compareTo(bal.total) == 0);
    }

    @Test
    public void addPos() {
        MonetaryValue currValue = new MonetaryValue(25);
        doReturn(currValue).when(spy).getCurrentValue(new MonetaryValue(25d));
        bal.obligations = new MonetaryValue(25d);
        bal.total = new MonetaryValue(25d);
        double price = 5.01d;
        item.catalog.price = new MonetaryValue(price);
        item.quantity = 4;
        MonetaryValue expected = new MonetaryValue(45.04);
        List<FundingCategory> Categories = new ArrayList<>();

        spy.applyValues(bal,Categories, item, null);

        verify(spy, times(2)).getCurrentValue(new MonetaryValue(25d));
        assertTrue(expected.compareTo(bal.obligations) == 0 );
        assertTrue(expected.compareTo(bal.total) == 0);
    }


}
