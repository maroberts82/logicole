package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class WBSMemorandumValidatorTest {


    @InjectMocks
    private WbsMemorandumValidator val;

    private FundingSource fundingSource;

    @Test
    public void okTest() {
        fundingSource = new FundingSource();
        fundingSource.subType = EFundingSourceSubType.LOG;

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }

    @Test
    public void failTest() {
        fundingSource = new FundingSource();
        fundingSource.subType = EFundingSourceSubType.MEMORANDUM;

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 1);
    }

}
