package logicole.servers.finance.business.processor;

import static org.junit.Assert.assertEquals;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.general.logging.ILogger;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class GetCurrentValueTest {

    @InjectMocks
    private ObligationAdd obAdd;
    @Mock
    private ILogger logger;

    @Test
    public void getCurrentValueNull() {

        MonetaryValue expected = new MonetaryValue(0);

        MonetaryValue returned = obAdd.getCurrentValue(null);

        assertEquals(expected, returned);
    }

    @Test
    public void getCurrentValue5() {

        MonetaryValue expected = new MonetaryValue(5d);

        MonetaryValue returned = obAdd.getCurrentValue(expected);

        assertEquals(expected, returned);
    }
}
