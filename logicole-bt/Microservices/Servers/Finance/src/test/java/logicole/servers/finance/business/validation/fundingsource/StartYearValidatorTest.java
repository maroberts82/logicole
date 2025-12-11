package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class StartYearValidatorTest {

    @Mock
    private FinanceCommonUtil financeCommonUtil;
    @InjectMocks
    private StartYearValidator val;

    private FundingSource fundingSource;

    @Before
    public void setup() {
        fundingSource = new FundingSource();
    }

    @Test
    public void mainAccountCodeNullTest() {

        String startFy = null;
        fundingSource.startFiscalYear = startFy;
        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    @Test
    public void mainAccountTooLateTest() {

        String startFy = "2019";
        fundingSource.startFiscalYear = startFy;
        fundingSource.duration = 1;
        Mockito.when(financeCommonUtil.getCurrentFiscalYear()).thenReturn("2018");

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    @Test
    public void mainAccountOkTest() {

        String startFy = "2018";
        fundingSource.startFiscalYear = startFy;
        fundingSource.duration = 1;
        Mockito.when(financeCommonUtil.getCurrentFiscalYear()).thenReturn("2018");

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }
}
