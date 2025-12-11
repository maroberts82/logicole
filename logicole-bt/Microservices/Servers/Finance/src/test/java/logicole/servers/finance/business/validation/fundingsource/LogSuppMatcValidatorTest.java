package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.SLOA;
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
public class LogSuppMatcValidatorTest {

    @Mock
    private FundingSourceManager fundingSourceManager;
    @InjectMocks
    private LogSuppMatcValidator  val;

    private FundingSource fundingSource;

    @Before
    public void setup() {

        fundingSource = new FundingSource();
        fundingSource.owningOrg = new OrganizationRef();
        fundingSource.owningOrg.id = "3";
        fundingSource.type = EFundingSourceType.APPROPRIATION;
        fundingSource.subType = EFundingSourceSubType.ADMINISTRATIVE;
    }

    @Test
    public void logSuppMatcValidator_pass() {
        List<FundingSource> fundingSources = new ArrayList<>();
        fundingSource.subType = EFundingSourceSubType.SUPPLEMENTAL;

        doReturn(fundingSources).when(fundingSourceManager).getActiveFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),0);
    }

    @Test
    public void logSuppMatcValidator_notMatch() {
        List<FundingSource> fundingSources = new ArrayList<>();
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.mainAccountType = "TEST";
        FundingSource fs1 = new FundingSource();
        fs1.sloa = new SLOA();
        fs1.sloa.mainAccountType = "PASS";
        fundingSources.add(fs1);

        doReturn(fundingSources).when(fundingSourceManager).getActiveFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),0);
    }

    @Test
    public void logSuppMatcValidator_null() {
        fundingSource.subType = EFundingSourceSubType.LOG;

        doReturn(null).when(fundingSourceManager).getActiveFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),0);
    }

    @Test
    public void logSuppMatcValidator() {
        List<FundingSource> fundingSources = new ArrayList<>();
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.mainAccountType = "TEST";
        FundingSource fs1 = new FundingSource();
        fs1.sloa = new SLOA();
        fs1.sloa.mainAccountType = "PASS";
        FundingSource fs2 = new FundingSource();
        fs2.sloa = new SLOA();
        fs2.sloa.mainAccountType = "TEST";
        fundingSources.add(fs1);
        fundingSources.add(fs2);

        doReturn(fundingSources).when(fundingSourceManager).getActiveFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),1);
    }

    @Test
    public void logSuppMatcValidator_nullSLOA() {
        List<FundingSource> fundingSources = new ArrayList<>();
        fundingSource.sloa = null;
        FundingSource fs1 = new FundingSource();
        fs1.sloa = new SLOA();
        fs1.sloa.mainAccountType = "TEST";
        fundingSources.add(fs1);

        doReturn(fundingSources).when(fundingSourceManager).getActiveFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),1);
    }

    @Test
    public void logSuppMatcValidator_nullSLOA2() {
        List<FundingSource> fundingSources = new ArrayList<>();
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.mainAccountType = "TEST";
        FundingSource fs1 = new FundingSource();
        fs1.sloa = null;
        fundingSources.add(fs1);

        doReturn(fundingSources).when(fundingSourceManager).getActiveFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),1);
    }
}
