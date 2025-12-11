package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.finance.referencedata.FunctionalArea;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.servers.finance.business.FinanceAdminManager;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class FunctionalAreaValidatorTest {

    @Mock
    private FinanceAdminManager financeAdminManager;
    @InjectMocks
    private FunctionalAreaValidator val;

    private FundingSource fundingSource;

    @Before
    public void setup() {
        fundingSource = new FundingSource();
    }

    @Test
    public void expirationValidatorNullTest() {

        String functionalAreaIn = "fai";
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.functionalArea = functionalAreaIn;
        String accountingSystemName = "asn";
        fundingSource.financialSystemRef = new FinancialSystemRef();
        fundingSource.financialSystemRef.name = accountingSystemName;
        FunctionalArea functionalArea = null;
        Mockito.when(financeAdminManager.getFunctionalArea(accountingSystemName, functionalAreaIn)).thenReturn(functionalArea);

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    @Test
    public void expirationValidatorNotNullTest() {

        String functionalAreaIn = "fai";
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.functionalArea = functionalAreaIn;
        String accountingSystemName = "asn";
        fundingSource.financialSystemRef = new FinancialSystemRef();
        fundingSource.financialSystemRef.name = accountingSystemName;
        FunctionalArea functionalArea = new FunctionalArea();
        Mockito.when(financeAdminManager.getFunctionalArea(accountingSystemName, functionalAreaIn)).thenReturn(functionalArea);

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }

}
