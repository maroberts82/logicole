package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class EndYearValidatorTest {

    @Mock
    private FinanceCommonUtil financeCommonUtil;
    @InjectMocks
    private EndYearValidator val;

    private FundingSource fundingSource;

    @Before
    public void setup() {
        fundingSource = new FundingSource();
    }

    @Test
    public void endfyValidatorNullTest() {
        String startFy = "2018";
        fundingSource.startFiscalYear = startFy;
        String endFy = null;
        fundingSource.endFiscalYear = endFy;

        Integer duration = 1;
        fundingSource.duration = duration;

        String currFy = "2018";
        Mockito.when(financeCommonUtil.getCurrentFiscalYear()).thenReturn(currFy);


        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }

    @Test
    public void endfyValidatorLessCurrentTest() {
        String startFy = "2017";
        fundingSource.startFiscalYear = startFy;
        String endFy = "2017";
        fundingSource.endFiscalYear = endFy;

        Integer duration = 1;
        fundingSource.duration = duration;

        String currFy = "2018";
        Mockito.when(financeCommonUtil.getCurrentFiscalYear()).thenReturn(currFy);


        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    @Test
    public void endfyValidatorStartPlusDurationTest() {
        String startFy = "2017";
        fundingSource.startFiscalYear = startFy;
        String endFy = "2018";
        fundingSource.endFiscalYear = endFy;
        fundingSource.duration = 1;

        Integer duration = 0;
        fundingSource.duration = duration;

        String currFy = "2018";
        Mockito.when(financeCommonUtil.getCurrentFiscalYear()).thenReturn(currFy);


        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }


    @Test
    public void endfyValidatorTest() {
        String startFy = "2017";
        fundingSource.startFiscalYear = startFy;
        String endFy = "2018";
        fundingSource.endFiscalYear = endFy;
        fundingSource.duration = 2;

        String currFy = "2018";
        Mockito.when(financeCommonUtil.getCurrentFiscalYear()).thenReturn(currFy);


        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }

}
