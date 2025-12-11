package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.FundingSourceField;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import logicole.servers.finance.business.FundingSourceManager;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.*;

@RunWith(MockitoJUnitRunner.class)
public class WBSFundedProgramValidatorTest {


    @Mock
    private FundingSourceManager fundingSourceManager;
    @Mock
    private FinanceCommonUtil financeCommonUtil;
    @InjectMocks
    private WBSFundedProgramValidator val;

    private FundingSource fundingSource;

    @Test
    public void okTest() {
        String fundId = "F";
        String programName = "PN";
        String fiscalYear = "2018";
        Mockito.when(financeCommonUtil.getCurrentFiscalYear()).thenReturn(fiscalYear);

        List<FundingSource> fundingSources = new ArrayList<>();
        fundingSource = getFundingSource(programName, fundId);
        fundingSources.add(fundingSource);

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }

    @Test
    public void nullTest() {
        fundingSource = getFundingSource(null, null);

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }

    @Test
    public void notArmyTest() {
        String fundId = "1";
        String fiscalYear = "2018";
        Mockito.when(financeCommonUtil.getCurrentFiscalYear()).thenReturn(fiscalYear);

        fundingSource = getFundingSource("PM", fundId);

        List<FundingSource> fundingSources = new ArrayList<>();
        FundingSource fs = getFundingSource("", "not the same as fundId");
        fundingSources.add(fs);

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }

    @Test
    public void failNotSecondNullTest() {
        String fundId = "F";
        String programName = "PN";
        fundingSource = getFundingSource(programName, fundId);

        String fiscalYear = "2018";
        Mockito.when(financeCommonUtil.getCurrentFiscalYear()).thenReturn(fiscalYear);

        List<FundingSource> fundingSources = new ArrayList<>();
        FundingSource fs = getFundingSource(programName, "");
        fundingSources.add(fs);

        Mockito.when(fundingSourceManager.getFundingSourceByProgramNameAndFiscalYear(programName, fiscalYear))
                .thenReturn(fundingSources);

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    private FundingSource getFundingSource(String programName, String fundId) {
        FundingSource fs = new FundingSource();
        fs.financialSystemFields = new ArrayList<>();
        FundingSourceField fsf = new FundingSourceField();
        fs.financialSystemFields.add(fsf);
        fsf.name = WBSFundedProgramValidator.FUND_ID;
        fsf.value = fundId;

        FundingSourceField fsf2 = new FundingSourceField();
        fs.financialSystemFields.add(fsf2);
        fsf2.name = WBSFundedProgramValidator.FUNDED_PROGRAM;
        fsf2.value = programName;

        return fs;
    }

}
