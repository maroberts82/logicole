package logicole.servers.finance.business.validation.fundingnode;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.FundingNodeConfigChild;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.servers.finance.business.FundingNodeManager;
import org.bson.types.ObjectId;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FundingChildCategoryTargetValidatorTest {
    @InjectMocks
    @Spy
    private FundingChildCategoryTargetValidator validator;

    @Mock
    private FundingNode fundingNode;
    @Mock
    private FundingNodeChild fundingChild;
    @Mock
    private FundingNodeConfig fundingNodeConfig;
    @Mock
    private FundingNodeConfigChild fundingNodeConfigChild;
    @Mock
    private FundingCategory fundingCategory;
    @Mock
    private FundingNodeManager fundingNodeManager;
    @Mock
    private FinancialSystemRef financialSystemRef;
    @Mock
    private FundingSourceRef fundingSourceRef;
    @Mock
    private ProcessingBalance processingBalance;

    @Before
    public void setup() {
        fundingNode = new FundingNode();
        fundingNode._id = ObjectId.get();
        fundingNode.target = new MonetaryValue(100);
        fundingSourceRef = new FundingSourceRef();
        financialSystemRef = new FinancialSystemRef();
        financialSystemRef.id = "A";
        financialSystemRef.name = "GFEBS";
        fundingSourceRef.financialSystemRef = financialSystemRef;
        fundingSourceRef.type = EFundingSourceType.APPROPRIATION;
        fundingSourceRef.subType = EFundingSourceSubType.LOG;
        fundingNode.fundingSourceRefs.add(fundingSourceRef);
        fundingCategory = new FundingCategory();
        fundingCategory.commodityCodeRef.code = "TEST";
        fundingCategory.target = new MonetaryValue(100);
        fundingNode.categories = new ArrayList<>();
        fundingNode.categories.add(fundingCategory);
        FundingCategory category2 = new FundingCategory();
        category2.commodityCodeRef.code = "TEST2";
        category2.target = new MonetaryValue(0);
        fundingNode.categories.add(category2);

        fundingChild = new FundingNodeChild();
        fundingChild.id = "2";
        fundingChild.target = new MonetaryValue(100);
        fundingChild.fundingSourceRef = fundingSourceRef;
        fundingChild.categories = new ArrayList<>();
        fundingChild.categories.add(fundingCategory);
        fundingNode.children = new ArrayList<>();
        fundingNode.children.add(fundingChild);

        processingBalance = new ProcessingBalance();
        processingBalance.fundingNode = fundingNode;

        fundingNodeConfig = new FundingNodeConfig();
        fundingNodeConfigChild = new FundingNodeConfigChild();
        fundingNodeConfigChild.type = "EXPENSE";
        fundingNodeConfigChild.allowCategoryTargets = true;
        fundingNodeConfigChild.requireCategoryTargets = false;
        fundingNodeConfig.children = new ArrayList<>();
        fundingNodeConfig.children.add(fundingNodeConfigChild);
    }

    @Test
    public void validate() {
        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);
        when(fundingNodeManager.getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class)))
                .thenReturn(fundingNodeConfig);
        when(fundingNodeManager.getConfigChild(any(String.class), any(FundingNodeConfig.class)))
                .thenReturn(fundingNodeConfigChild);

        List<String> msgs = validator.validate(fundingChild, fundingNode.getId());

        verify(fundingNodeManager).getFundingNodeById(any(String.class));
        verify(fundingNodeManager).getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));
        verify(fundingNodeManager).getConfigChild(any(String.class), any(FundingNodeConfig.class));
        Assert.assertNotNull(msgs);
        Assert.assertEquals(0, msgs.size());
    }

    @Test
    public void validate_NoTargets() {
        fundingNodeConfigChild.allowCategoryTargets = false;
        fundingCategory.target = new MonetaryValue(0);
        fundingChild.categories = new ArrayList<>();
        fundingChild.categories.add(fundingCategory);

        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);
        when(fundingNodeManager.getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class)))
                .thenReturn(fundingNodeConfig);
        when(fundingNodeManager.getConfigChild(any(String.class), any(FundingNodeConfig.class)))
                .thenReturn(fundingNodeConfigChild);

        List<String> msgs = validator.validate(fundingChild, fundingNode.getId());

        verify(fundingNodeManager).getFundingNodeById(any(String.class));
        verify(fundingNodeManager).getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));
        verify(fundingNodeManager).getConfigChild(any(String.class), any(FundingNodeConfig.class));
        Assert.assertNotNull(msgs);
        Assert.assertEquals(0, msgs.size());
    }

    @Test
    public void validate_NullParent() {
        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(null);

        List<String> msgs = validator.validate(fundingChild, fundingNode.getId());

        verify(fundingNodeManager).getFundingNodeById(any(String.class));
        Assert.assertNotNull(msgs);
        Assert.assertEquals(1, msgs.size());
    }

    @Test
    public void validate_NullFundingSource() {
        fundingChild.fundingSourceRef = null;

        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);

        List<String> msgs = validator.validate(fundingChild, fundingNode.getId());

        verify(fundingNodeManager).getFundingNodeById(any(String.class));
        Assert.assertNotNull(msgs);
        Assert.assertEquals(1, msgs.size());
    }

    @Test
    public void validate_NullConfig() {
        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);
        when(fundingNodeManager.getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class)))
                .thenReturn(null);

        List<String> msgs = validator.validate(fundingChild, fundingNode.getId());

        verify(fundingNodeManager).getFundingNodeById(any(String.class));
        verify(fundingNodeManager).getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));
        Assert.assertNotNull(msgs);
        Assert.assertEquals(1, msgs.size());
    }

    @Test
    public void validate_NullConfigChild() {
        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);
        when(fundingNodeManager.getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class)))
                .thenReturn(fundingNodeConfig);
        when(fundingNodeManager.getConfigChild(any(String.class), any(FundingNodeConfig.class)))
                .thenReturn(null);

        List<String> msgs = validator.validate(fundingChild, fundingNode.getId());

        verify(fundingNodeManager).getFundingNodeById(any(String.class));
        verify(fundingNodeManager).getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));
        verify(fundingNodeManager).getConfigChild(any(String.class), any(FundingNodeConfig.class));
        Assert.assertNotNull(msgs);
        Assert.assertEquals(1, msgs.size());
    }

    @Test
    public void validate_RequireTargetsFail() {
        fundingNodeConfigChild.requireCategoryTargets = true;
        fundingCategory.target = new MonetaryValue(0);
        fundingChild.categories = new ArrayList<>();
        fundingChild.categories.add(fundingCategory);

        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);
        when(fundingNodeManager.getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class)))
                .thenReturn(fundingNodeConfig);
        when(fundingNodeManager.getConfigChild(any(String.class), any(FundingNodeConfig.class)))
                .thenReturn(fundingNodeConfigChild);

        List<String> msgs = validator.validate(fundingChild, fundingNode.getId());

        verify(fundingNodeManager).getFundingNodeById(any(String.class));
        verify(fundingNodeManager).getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));
        verify(fundingNodeManager).getConfigChild(any(String.class), any(FundingNodeConfig.class));
        Assert.assertNotNull(msgs);
        Assert.assertEquals(2, msgs.size());
    }

    @Test
    public void validate_AllowTargetsFail() {
        fundingNodeConfigChild.requireCategoryTargets = true;
        fundingNodeConfigChild.allowCategoryTargets = false;

        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);
        when(fundingNodeManager.getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class)))
                .thenReturn(fundingNodeConfig);
        when(fundingNodeManager.getConfigChild(any(String.class), any(FundingNodeConfig.class)))
                .thenReturn(fundingNodeConfigChild);

        List<String> msgs = validator.validate(fundingChild, fundingNode.getId());

        verify(fundingNodeManager).getFundingNodeById(any(String.class));
        verify(fundingNodeManager).getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));
        verify(fundingNodeManager).getConfigChild(any(String.class), any(FundingNodeConfig.class));
        Assert.assertNotNull(msgs);
        Assert.assertEquals(1, msgs.size());
    }

    @Test
    public void validate_TargetsNotEqual() {
        fundingNodeConfigChild.requireCategoryTargets = false;
        fundingNodeConfigChild.allowCategoryTargets = true;
        fundingCategory.target = new MonetaryValue(10);
        fundingChild.categories = new ArrayList<>();
        fundingChild.categories.add(fundingCategory);

        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);
        when(fundingNodeManager.getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class)))
                .thenReturn(fundingNodeConfig);
        when(fundingNodeManager.getConfigChild(any(String.class), any(FundingNodeConfig.class)))
                .thenReturn(fundingNodeConfigChild);

        List<String> msgs = validator.validate(fundingChild, fundingNode.getId());

        verify(fundingNodeManager).getFundingNodeById(any(String.class));
        verify(fundingNodeManager).getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));
        verify(fundingNodeManager).getConfigChild(any(String.class), any(FundingNodeConfig.class));
        Assert.assertNotNull(msgs);
        Assert.assertEquals(1, msgs.size());
    }

    @Test
    public void validate_ChildTargetsTotalFail() {

        FundingCategory category1 = new FundingCategory();
        category1.commodityCodeRef.code = "TEST";
        category1.target = new MonetaryValue(50);
        fundingChild.categories.clear();
        fundingChild.categories.add(category1);
        FundingCategory category2 = new FundingCategory();
        category2.commodityCodeRef.code = "TEST2";
        category2.target = new MonetaryValue(0);
        fundingChild.categories.add(category2);
        fundingNode.setNewObjectId();
        fundingNode.children.clear();
        fundingNode.children.add(fundingChild);
        processingBalance.fundingNode = fundingNode;
        fundingNodeConfigChild.requireCategoryTargets = true;
        fundingNodeConfigChild.allowCategoryTargets = true;
        fundingSourceRef.financialSystemRef.id = "a";

        when(fundingNodeManager.getFundingNodeById(any(String.class))).thenReturn(processingBalance);
        when(fundingNodeManager.getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class)))
                .thenReturn(fundingNodeConfig);
        when(fundingNodeManager.getConfigChild(any(String.class), any(FundingNodeConfig.class)))
                .thenReturn(fundingNodeConfigChild);

        List<String> msgs = validator.validate(fundingChild, fundingNode.getId());

        verify(fundingNodeManager).getFundingNodeById(any(String.class));
        verify(fundingNodeManager).getFundingNodeConfigByType(any(String.class), any(EFundingSourceType.class), any(EFundingSourceSubType.class));
        verify(fundingNodeManager).getConfigChild(any(String.class), any(FundingNodeConfig.class));
        Assert.assertNotNull(msgs);
        Assert.assertEquals(2, msgs.size());
    }

}
