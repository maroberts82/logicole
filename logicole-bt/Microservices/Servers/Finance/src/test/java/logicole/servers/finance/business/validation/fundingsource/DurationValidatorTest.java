package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.servers.finance.business.FinanceAdminManager;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.*;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class DurationValidatorTest {

    @Mock
    private FinanceAdminManager financeAdminManager;
    @InjectMocks
    private DurationValidator val;

    private FundingSource fundingSource;

    @Before
    public void setup() {
        fundingSource = new FundingSource();
    }

    @Test
    public void durationValidatorNegTest() {
        fundingSource.duration = -1;

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    @Test
    public void durationValidatorNotContainTest() {
        fundingSource.duration = 1;

        String orgId = "orgid";
        fundingSource.owningOrg = new OrganizationRef();
        fundingSource.owningOrg.name = orgId;
        String financialSystemName = "fs";
        fundingSource.financialSystemRef = new FinancialSystemRef();
        fundingSource.financialSystemRef.name = financialSystemName;
        String mac = "mac";
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.mainAccountCode = mac;

        List<Integer> durations = new ArrayList<>();
        Mockito.when(financeAdminManager.getDurationsBySiteMac(orgId, financialSystemName, mac)).thenReturn(durations);

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }

    @Test
    public void durationValidatorContainTest() {
        fundingSource.duration = 1;

        String orgId = "orgid";
        fundingSource.owningOrg = new OrganizationRef();
        fundingSource.owningOrg.name = orgId;
        String financialSystemName = "fs";
        fundingSource.financialSystemRef = new FinancialSystemRef();
        fundingSource.financialSystemRef.name = financialSystemName;
        String mac = "mac";
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.mainAccountCode = mac;

        List<Integer> durations = new ArrayList<>();
        durations.add(1);
        Mockito.when(financeAdminManager.getDurationsBySiteMac(orgId, financialSystemName, mac)).thenReturn(durations);

        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }
}
