package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.validation.FinanceValidationGroup;
import logicole.common.datamodels.finance.validation.FinanceValidationRef;
import logicole.common.general.util.CdiUtil;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FundingNodeValidatorTest {

    @InjectMocks
    @Spy
    private FundingNodeValidator fundingNodeValidator;

    @Mock
    private CdiUtil cdiUtil;
    @Mock
    private FundingNode fundingNode;

    @Before
    public void setup() {
        fundingNode = new FundingNode();
    }

    @Test
    public void getChildValidationNameTest() {
        FundingSourceRef fundingSourceRef = new FundingSourceRef();
        fundingSourceRef.type = EFundingSourceType.APPROPRIATION;
        fundingSourceRef.subType = EFundingSourceSubType.ADMINISTRATIVE;
        fundingSourceRef.financialSystemRef = new FinancialSystemRef();
        fundingSourceRef.financialSystemRef.name = "Test";
        FundingNodeChild fundingNodeChild = new FundingNodeChild();
        fundingNodeChild.fundingSourceRef = fundingSourceRef;

        String result = fundingNodeValidator.getChildValidationName(fundingNodeChild);

        assertNotNull(result);
        String expected = "test-subtype-" + FundingNodeValidator.CHILDVALIDATOR ;
        assertEquals(expected, result);

    }

    @Test
    public void getValidationNameTest() {
        FundingSourceRef fundingSourceRef = new FundingSourceRef();
        fundingSourceRef.type = EFundingSourceType.APPROPRIATION;
        fundingSourceRef.subType = EFundingSourceSubType.LOG;
        fundingSourceRef.financialSystemRef = new FinancialSystemRef();
        fundingSourceRef.financialSystemRef.name = "Test";
        fundingNode.fundingSourceRefs.add(fundingSourceRef);

        String result = fundingNodeValidator.getValidationName(fundingNode);

        assertNotNull(result);
        String expected = "test-subtype-" + FundingNodeValidator.VALIDATOR;
        assertEquals(expected, result);

    }

    @Test
    public void validateFundingChildTest() {
        String parentId = "1";
        FinanceValidationGroup group = new FinanceValidationGroup();

        List<FinanceValidationRef> vals = new ArrayList<>();
        List<IFundingNodeValidation> iVals = new ArrayList<>();

        when(fundingNodeValidator.getValidators(vals)).thenReturn(iVals);
        FundingNodeChild fundingNodeChild = new FundingNodeChild();

        fundingNodeValidator.validateFundingChild(fundingNodeChild, parentId, group);

        verify(fundingNodeValidator).getValidators(vals);

    }

    @Test
    public void validateFundingNodeTest() {
        FinanceValidationGroup group = new FinanceValidationGroup();

        List<FinanceValidationRef> vals = new ArrayList<>();
        List<IFundingNodeValidation> iVals = new ArrayList<>();

        when(fundingNodeValidator.getValidators(vals)).thenReturn(iVals);

        fundingNodeValidator.validateFundingNode(fundingNode, group);

        verify(fundingNodeValidator).getValidators(vals);

    }
}
