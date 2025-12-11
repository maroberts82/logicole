package logicole.servers.finance.business.validation.fundingsource;

import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.FundingSourceField;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.servers.finance.business.FinanceAdminManager;
import org.junit.*;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

@RunWith(MockitoJUnitRunner.class)
public class WbsFieldPresenceValidatorTest {

    @Mock
    private FinanceAdminManager financeAdminManager;
    @InjectMocks
    private WbsFieldPresenceValidator val;

    private FundingSource fundingSource;

    private FinancialSystem financialSystem;

    @Before
    public void setup() {
        fundingSource = buildFundingSource();
    }


    @Test
    public void okTest() {
        List<String> messages = val.validate(fundingSource);
        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() == 0);
    }

    @Test
    public void failTest() {

        fundingSource.description = null;
        testFail();
        fundingSource.sloa.projectIdentifier = null;
        testFail();
        fundingSource.sloa.functionalArea = null;
        testFail();


    }

    @Test
    public void failFieldsTest() {
        fundingSource.financialSystemFields.get(0).value = null;
        testFail();
    }
    private void testFail() {
        List<String> messages = val.validate(fundingSource);

        Assert.assertNotNull(messages);
        Assert.assertTrue(messages.size() > 0);
    }
    private FundingSource buildFundingSource() {
        FundingSource fs = new FundingSource();
        fs.description = "fundingSource.description";
        fs.sloa = new SLOA();
        fs.sloa.activity = "1";
        fs.sloa.agencyAccountingId = "1";
        fs.sloa.agencyDisbursingId = "1";
        fs.sloa.availabilityType = "1";
        fs.sloa.budgetAllotmentLineItemId = "1";
        fs.sloa.budgetLineItemId = "1";
        fs.sloa.budgetActivity = "1";
        fs.sloa.budgetSubActivity = "1";
        fs.sloa.businessEventType = "1";
        fs.sloa.costCenter = "1";
        fs.sloa.costElement = "1";
        fs.sloa.departmentRegular = "1";
        fs.sloa.departmentTransfer = "1";
        fs.sloa.functionalArea = "1";
        fs.sloa.fundingCenter = "1";
        fs.sloa.mainAccountCode = "1";
        fs.sloa.mainAccountType = "1";
        fs.sloa.mainAccountType = "1234";
        fs.sloa.objectClass = "1";
        fs.sloa.projectIdentifier = "1";
        fs.sloa.reimbursable = "1";
        fs.sloa.subAccount = "1";
        fs.sloa.subAllocationHolder = "1";
        fs.sloa.subClass = "1";
        fs.sloa.workOrderId = "1";
        fs.sloa.fundCode = "1";

        List<FundingSourceField> fundingSourceFields = new ArrayList<>();

        fs.financialSystemFields = fundingSourceFields;
        FundingSourceField fsf = new FundingSourceField();
        fsf.value = "1";
        fsf.name = WbsFieldPresenceValidator.FUND_ID;
        fundingSourceFields.add(fsf);

        FundingSourceField fsf2 = new FundingSourceField();
        fsf2.value = "1";
        fsf2.name = WbsFieldPresenceValidator.RESPONSIBLE_COST_CENTER;
        fundingSourceFields.add(fsf2);
        return fs;
    }

}
