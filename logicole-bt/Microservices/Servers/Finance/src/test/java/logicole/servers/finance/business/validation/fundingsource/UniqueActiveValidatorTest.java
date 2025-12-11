package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.servers.finance.business.FundingSourceManager;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;

@RunWith(MockitoJUnitRunner.class)
public class UniqueActiveValidatorTest {

    @Mock
    private FundingSourceManager fundingSourceManager;
    @InjectMocks
    private UniqueActiveValidator val;

    private FundingSource fundingSource;

    @Before
    public void setup() {

        fundingSource = new FundingSource();
        fundingSource.owningOrg = new OrganizationRef();
        fundingSource.owningOrg.id = "1";
        fundingSource.type = EFundingSourceType.APPROPRIATION;
        fundingSource.subType = EFundingSourceSubType.ADMINISTRATIVE;
    }

    @Test
    public void uniqueActiveValidatorTest_pass() {
        List<FundingSource> fundingSources = new ArrayList<>();

        doReturn(fundingSources).when(fundingSourceManager).getActiveFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),0);
    }

    @Test
    public void uniqueActiveValidatorTest_null() {
        doReturn(null).when(fundingSourceManager).getActiveFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),0);
    }

    @Test
    public void uniqueActiveValidatorTest() {
        List<FundingSource> fundingSources = new ArrayList<>();
        fundingSource.startFiscalYear = "2019";
        fundingSource.endFiscalYear = "2019";
        FundingSource fs1 = new FundingSource();
        fs1.startFiscalYear = "2018";
        fs1.endFiscalYear = "2018";
        FundingSource fs2 = new FundingSource();
        fs2.startFiscalYear = "2019";
        fs2.endFiscalYear = "2019";
        FundingSource fs3 = new FundingSource();
        fs3.startFiscalYear = "2018";
        fs3.endFiscalYear = "2019";
        FundingSource fs4 = new FundingSource();
        fs4.startFiscalYear = "2019";
        fs4.endFiscalYear = "2018";
        fundingSources.add(fs1);
        fundingSources.add(fs2);
        fundingSources.add(fs3);
        fundingSources.add(fs4);

        doReturn(fundingSources).when(fundingSourceManager).getActiveFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),4);
    }
}
