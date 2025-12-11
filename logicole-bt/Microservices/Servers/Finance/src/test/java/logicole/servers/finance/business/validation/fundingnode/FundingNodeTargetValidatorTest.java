package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.validation.FinanceValidationResponse;
import logicole.servers.finance.business.balance.ProcessingBalanceFactory;
import org.bson.types.ObjectId;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FundingNodeTargetValidatorTest {
    @InjectMocks
    @Spy
    private FundingNodeTargetValidator validator;

    @Mock
    private ProcessingBalanceFactory processingBalanceFactory;

    private FundingCategory fundingCategory;
    private ProcessingBalance processingBalance;
    private FundingNode project;
    private FundingNodeChild expense1;
    private FundingCategory fcChild1;

    @Before
    public void setup() {
        //Project
        project = new FundingNode();
        project._id = ObjectId.get();
        project.target = new MonetaryValue(100);
        project.name = "projectName";
        project.fundingNodeType = "PROJECT";
        fundingCategory = new FundingCategory();
        fundingCategory.commodityCodeRef.code = "TEST";
        fundingCategory.commodityCodeRef.id = "123";
        fundingCategory.target = new MonetaryValue(90);
        project.categories.add(fundingCategory);
        FundingCategory category2 = new FundingCategory();
        category2.commodityCodeRef.code = "TEST2";
        category2.commodityCodeRef.id = "234";
        category2.target = new MonetaryValue(10);
        project.categories.add(category2);

        expense1 = new FundingNodeChild();
        expense1.id = "1";
        expense1.name = "expense1Name";
        expense1.fundingNodeType = "EXPENSE";
        expense1.target = new MonetaryValue(50);
        expense1.categories = new ArrayList<>();
        fcChild1 = new FundingCategory();
        fcChild1.commodityCodeRef.code = "TEST";
        fcChild1.commodityCodeRef.id = "123";
        fcChild1.target = new MonetaryValue(40);
        expense1.categories.add(fcChild1);
        FundingCategory fcChild2 = new FundingCategory();
        fcChild2.commodityCodeRef.code = "TEST";
        fcChild2.commodityCodeRef.id = "234";
        fcChild2.target = new MonetaryValue(10);
        expense1.categories.add(fcChild2);
        project.children = new ArrayList<>();
        project.children.add(expense1);

        FundingNodeChild expense2 = new FundingNodeChild();
        expense2.id = "2";

        processingBalance = new ProcessingBalance();

    }

    @Test
    public void validate1() {
        processingBalance.childTargets = new MonetaryValue(60);
        when(processingBalanceFactory.getProcessingBalance(project)).thenReturn(processingBalance);

        FinanceValidationResponse response = new FinanceValidationResponse();
        validator.checkForZeroOutTargets(project, response);

        assertNotNull(response.errors);
        System.out.println(response.errors);
        assertEquals(0, response.errors.size());
    }

    @Test
    public void validate2() {
        processingBalance.childTargets = new MonetaryValue(60);
        expense1.balances.total = new MonetaryValue(110);
        when(processingBalanceFactory.getProcessingBalance(project)).thenReturn(processingBalance);

        FinanceValidationResponse response = new FinanceValidationResponse();
        validator.checkForZeroOutTargets(project, response);

        assertNotNull(response.errors);
        System.out.println(response.errors);
        assertEquals(1, response.errors.size());
    }

    @Test
    public void validate3() {
        processingBalance.childTargets = new MonetaryValue(60);
        project.balances.total = new MonetaryValue(110);
        when(processingBalanceFactory.getProcessingBalance(project)).thenReturn(processingBalance);

        FinanceValidationResponse response = new FinanceValidationResponse();
        validator.checkForZeroOutTargets(project, response);

        assertNotNull(response.errors);
        System.out.println(response.errors);
        assertEquals(1, response.errors.size());
    }

    @Test
    public void validate4() {
        processingBalance.childTargets = new MonetaryValue(60);
        project.balances.total = new MonetaryValue(90);
        FundingCategory projectCat1 = project.categories.get(0);
        projectCat1.target = new MonetaryValue(80);
        projectCat1.balances.total = new MonetaryValue(90);
        when(processingBalanceFactory.getProcessingBalance(project)).thenReturn(processingBalance);

        FinanceValidationResponse response = new FinanceValidationResponse();
        validator.checkForZeroOutTargets(project, response);

        assertNotNull(response.errors);
        System.out.println(response.errors);
        assertEquals(1, response.errors.size());
    }

    @Test
    public void validate5() {
        processingBalance.childTargets = new MonetaryValue(160);
        project.balances.total = new MonetaryValue(90);
        FundingCategory projectCat1 = project.categories.get(0);
        projectCat1.target = new MonetaryValue(80);
        projectCat1.balances.total = new MonetaryValue(90);
        when(processingBalanceFactory.getProcessingBalance(project)).thenReturn(processingBalance);

        FinanceValidationResponse response = new FinanceValidationResponse();
       validator.checkForZeroOutTargets(project, response);

        assertNotNull(response.errors);
        System.out.println(response.errors);
        assertEquals(1, response.errors.size());
    }

}
