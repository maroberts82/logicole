package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.referencedata.MainAccountCode;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.servers.finance.business.FinanceAdminManager;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class MainAccountCodeValidatorTest {

    @Mock
    private FinanceAdminManager financeAdminManager;
    @InjectMocks
    private MainAccountCodeValidator val;

    private FundingSource fundingSource;

    @Before
    public void setup() {
        fundingSource = new FundingSource();
    }

    @Test
    public void mainAccountCodeNullTest() {

        fundingSource.sloa = new SLOA();
        String code = "code";
        fundingSource.sloa.mainAccountCode = code;

        MainAccountCode mainAccountCode = null;
        Mockito.when(financeAdminManager.getMainAccountByCode(code))
            .thenReturn(mainAccountCode);

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    @Test
    public void expirationValidatorNotNullTest() {

        fundingSource.sloa = new SLOA();
        String code = "code";
        fundingSource.sloa.mainAccountCode = code;

        MainAccountCode mainAccountCode = new MainAccountCode();
        Mockito.when(financeAdminManager.getMainAccountByCode(code))
                .thenReturn(mainAccountCode);

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }
}
