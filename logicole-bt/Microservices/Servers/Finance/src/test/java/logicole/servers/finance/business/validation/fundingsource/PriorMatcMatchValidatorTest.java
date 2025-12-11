package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;

@RunWith(MockitoJUnitRunner.class)
public class PriorMatcMatchValidatorTest {

    @Mock
    private FundingSourceManager fundingSourceManager;
    @InjectMocks
    private PriorMatcMatchValidator val;

    private FundingSource fundingSource;

    @Before
    public void setup() {

        fundingSource = new FundingSource();
        fundingSource.owningOrg = new OrganizationRef();
        fundingSource.owningOrg.id = "2";
        fundingSource.type = EFundingSourceType.APPROPRIATION;
        fundingSource.subType = EFundingSourceSubType.ADMINISTRATIVE;
    }

    @Test
    public void priorMatcMatchValidator_pass() {
        List<FundingSource> fundingSources = new ArrayList<>();

        doReturn(fundingSources).when(fundingSourceManager).getExpiredFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),0);
    }

    @Test
    public void priorMatcMatchValidator_match() {
        List<FundingSource> fundingSources = new ArrayList<>();
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.mainAccountType = "TEST";
        FundingSource fs1 = new FundingSource();
        fs1.sloa = new SLOA();
        fs1.sloa.mainAccountType = "TEST";
        fs1.expiredDate = new Date();
        fundingSources.add(fs1);

        doReturn(fundingSources).when(fundingSourceManager).getExpiredFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),0);
    }

    @Test
    public void priorMatcMatchValidator_null() {
        doReturn(null).when(fundingSourceManager).getExpiredFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),0);
    }

    @Test
    public void priorMatcMatchValidator() {
        List<FundingSource> fundingSources = new ArrayList<>();
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.mainAccountType = "TEST";
        FundingSource fs1 = new FundingSource();
        fs1.sloa = new SLOA();
        fs1.sloa.mainAccountType = "TEST";
        LocalDate lesserDate = LocalDate.now().minusDays(1);
        fs1.expiredDate = java.sql.Date.valueOf(lesserDate);
        FundingSource fs2 = new FundingSource();
        fs2.sloa = new SLOA();
        fs2.sloa.mainAccountType = "FAIL";
        fs2.expiredDate = new Date();
        FundingSource fs3 = new FundingSource();
        fs3.sloa = new SLOA();
        fs3.sloa.mainAccountType = "TEST";
        lesserDate = LocalDate.now().minusDays(2);
        fs3.expiredDate = java.sql.Date.valueOf(lesserDate);
        fundingSources.add(fs1);
        fundingSources.add(fs2);
        fundingSources.add(fs3);

        doReturn(fundingSources).when(fundingSourceManager).getExpiredFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),1);
    }

    @Test
    public void priorMatcMatchValidator_nullSLOA() {
        List<FundingSource> fundingSources = new ArrayList<>();
        fundingSource.sloa = null;
        FundingSource fs1 = new FundingSource();
        fs1.sloa = new SLOA();
        fs1.sloa.mainAccountType = "TEST";
        fs1.expiredDate = new Date();
        fundingSources.add(fs1);

        doReturn(fundingSources).when(fundingSourceManager).getExpiredFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),1);
    }

    @Test
    public void priorMatcMatchValidator_nullSLOA2() {
        List<FundingSource> fundingSources = new ArrayList<>();
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.mainAccountType = "TEST";
        FundingSource fs1 = new FundingSource();
        fs1.sloa = null;
        fs1.expiredDate = new Date();
        fundingSources.add(fs1);

        doReturn(fundingSources).when(fundingSourceManager).getExpiredFundingSourcesByType(
                any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertEquals(messages.size(),1);
    }
}
