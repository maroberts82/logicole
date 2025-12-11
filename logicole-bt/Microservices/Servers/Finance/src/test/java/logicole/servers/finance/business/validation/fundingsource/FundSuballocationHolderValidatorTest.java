package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.servers.finance.business.FinanceAdminManager;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class FundSuballocationHolderValidatorTest {

    @Mock
    private FinanceAdminManager financeAdminManager;
    @InjectMocks
    private FundSuballocationholderValidator val;

    private FundingSource fundingSource;

    @Before
    public void setup() {
        fundingSource = new FundingSource();
    }

    @Test
    public void suballocationHolderValidatorNullTest() {

        fundingSource.sloa = new SLOA();
        String code = "code";
        fundingSource.sloa.mainAccountCode = code;
        fundingSource.financialSystemRef = new FinancialSystemRef();
        String financialSystem = "fs";
        fundingSource.financialSystemRef.name = financialSystem;
        String fundCode = fundingSource.sloa.fundCode;
        String subAllocationHolder = "sah";
        fundingSource.sloa.subAllocationHolder = subAllocationHolder;

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    @Test
    public void suballocationHolderValidatorNotNullTest() {

        fundingSource.sloa = new SLOA();
        String code = "code";
        fundingSource.sloa.mainAccountCode = code;
        fundingSource.financialSystemRef = new FinancialSystemRef();
        String financialSystem = "fs";
        fundingSource.financialSystemRef.name = financialSystem;
        String subAllocationHolder = "sah";
        fundingSource.sloa.subAllocationHolder = subAllocationHolder;

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }
}
