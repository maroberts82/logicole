package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.finance.AuthorizedOrg;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingSourceField;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.fundingsource.FundingSourceWrapper;
import logicole.servers.finance.business.FundingSourceManager;
import org.junit.Assert;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.List;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class WBSFundingChildCostCenterValidatorTest {

    @Mock
    private FundingSourceManager fundingSourceManager;
    @InjectMocks
    private WBSFundingChildCostCenterValidator validator;


    @Test
    public void testFundingSourceCostCentersMatch() {
        String costCenter = "costCenter";
        String responsibleCostCenter = costCenter;
        String buyerCostCenter = "a";

        runTest(costCenter, responsibleCostCenter, buyerCostCenter, false);
    }

    @Test
    public void testFundingSourceCostCentersEmpty() {
        String costCenter = "costCenter";
        String responsibleCostCenter = costCenter;
        String buyerCostCenter = "";

        runTest(costCenter, responsibleCostCenter, buyerCostCenter, false);
    }

    @Test
    public void testBuyerCostCentersMatch() {
        String costCenter = "costCenter";
        String responsibleCostCenter = "a";
        String buyerCostCenter = costCenter;

        runTest(costCenter, responsibleCostCenter, buyerCostCenter, false);
    }

    @Test
    public void testNoMatch() {
        String costCenter = "costCenter";
        String responsibleCostCenter = "responsibleCostCenter";
        String buyerCostCenter = "buyerCostCenter";

        runTest(costCenter, responsibleCostCenter, buyerCostCenter, true);
    }

    private void runTest(String costCenter, String responsibleCostCenter, String buyerCostCenter, boolean expextErrors){

        String parentId = "parentId";
        FundingNodeChild childNode = new FundingNodeChild();

        String fundingSourceId = "fsid";
        FundingSourceRef fundingSourceRef = new FundingSourceRef();
        fundingSourceRef.id = fundingSourceId;
        childNode.fundingSourceRef = fundingSourceRef;

        FundingSourceWrapper wrapper = new FundingSourceWrapper();
        FundingSource fundingSource = new FundingSource();
        fundingSource.sloa.costCenter = costCenter;
        FundingSourceField fundingSourceField = new FundingSourceField();
        fundingSourceField.name = "responsibleCostCenter";
        fundingSourceField.value = responsibleCostCenter;
        fundingSource.financialSystemFields.add(fundingSourceField);
        wrapper.fundingSource = fundingSource;

        AuthorizedOrg authorizedOrg = new AuthorizedOrg();
        childNode.authorizedOrgs.add(authorizedOrg);
        authorizedOrg.costCenter = buyerCostCenter;

        when(fundingSourceManager.getFundingSourceById(fundingSourceId)).thenReturn(wrapper);

        //
        List<String> messages = validator.validate(childNode, parentId);
        //
        verify(fundingSourceManager).getFundingSourceById(fundingSourceId);

        Assert.assertNotNull(messages);
        if (expextErrors) {
            Assert.assertTrue(messages.size() > 0);
        } else {
            Assert.assertEquals(0, messages.size());
        }
    }
}
