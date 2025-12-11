package logicole.servers.finance.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.FundingNodeConfigChild;
import logicole.common.datamodels.finance.FundingSourceContinuation;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.common.datamodels.finance.referencedata.FinancialSystemRef;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.user.CurrentUserBtRef;
import logicole.common.general.logging.ILogger;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.business.RequestData;
import logicole.servers.finance.business.balance.ProcessingBalanceFactory;
import logicole.servers.finance.dao.CommodityCodeDao;
import logicole.servers.finance.dao.FinancialSystemDao;
import logicole.servers.finance.dao.ForeignCurrencyDao;
import logicole.servers.finance.dao.FundCodeDao;
import logicole.servers.finance.dao.FundUsageTypeDao;
import logicole.servers.finance.dao.FundingNodeConfigDao;
import logicole.servers.finance.dao.FundingNodeDao;
import logicole.servers.finance.dao.FundingSourceContinuationDao;
import logicole.servers.finance.dao.FundingSourceDao;
import logicole.servers.finance.dao.MainAccountCodeDao;
import logicole.servers.finance.dao.MainAccountTypeDao;
import logicole.servers.finance.dao.SalesCodeTypeDao;
import logicole.servers.finance.dao.SubAllocationHolderDao;
import logicole.servers.finance.dao.SubClassDao;
import org.bson.types.ObjectId;
import org.junit.After;
import org.junit.AfterClass;
import org.junit.Before;
import org.junit.BeforeClass;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@RunWith(MockitoJUnitRunner.class)
public class FundingNodeManagerTest {

    private List<FundingSource> projectLst;
    private String financialSystem = "GFEBS";
    private EFundingSourceType type = EFundingSourceType.APPROPRIATION;
    private EFundingSourceSubType subType = EFundingSourceSubType.ADMINISTRATIVE;

    @Spy
    @InjectMocks
    private FundingNodeManager spy;

    @Mock
    private ILogger logger;
    @Mock
    private ProcessingBalanceFactory processingBalanceFactory;
    @Mock
    private SLOA sloa;
    @Mock
    private ObjectMapper objectMapper;
    @Mock
    private FinancialSystemDao financialSystemDao;
    @Mock
    private FinanceValidationManager financeValidationManager;
    @Mock
    private FundingSourceDao fundingSourceDao;
    @Mock
    private FundingSourceFactory fundingSourceFactory;

    private FundingNode fundingNode;
    @Mock
    private FundingNodeChild fundingNodeChild;
    @Mock
    private FundingSource fundingSource;
    @Mock
    private OrganizationRef OrganizationRef;
    @Mock
    private FundingNodeDao fundingNodeDao;
    @Mock
    private CommodityCodeDao commodityCodeDao;
    @Mock
    private FundingNodeConfigDao fundingNodeConfigDao;
    @Mock
    private FundingSourceContinuation fundingSourceContinuation;
    @Mock
    private FundingSourceContinuationDao fundingSourceContinuationDao;
    @Mock
    private ForeignCurrencyDao foreignCurrencyDao;
    @Mock
    private FundCodeDao fundCodeDao;
    @Mock
    private FundUsageTypeDao fundUsageTypeDao;
    @Mock
    private MainAccountCodeDao mainAccountCodeDao;
    @Mock
    private MainAccountTypeDao mainAccountTypeDao;
    @Mock
    private RequestData requestData;
    @Mock
    private SalesCodeTypeDao salesCodeTypeDao;
    @Mock
    private SubAllocationHolderDao subAllocationHolderDao;
    @Mock
    private SubClassDao subClassDao;
    //@Mock
   // private FundingNodeManager fundingNodeManager;


    @Captor
    ArgumentCaptor<String> stringArgumentCaptor;

    @BeforeClass
    public static void beforeClass()
    {


    }

    @AfterClass
    public static void afterClass() {

    }

    @Before
    public void setup() {

        sloa.projectIdentifier = "1";
        fundingSource.target = new MonetaryValue(1000.00);

        fundingSource.setId("1");
        fundingSource.sloa = sloa;
        projectLst = Arrays.asList(fundingSource);

        fundingNode = new FundingNode();
        fundingNode.setId(ObjectId.get().toHexString());
        fundingSource = new FundingSource();
        fundingSource.financialSystemRef = new FinancialSystemRef();
        fundingSource.financialSystemRef.id = "id";
        fundingSource.financialSystemRef.name = financialSystem;
        fundingSource.type = type;
        fundingSource.sloa = new SLOA();
        fundingSource.sloa.projectIdentifier = "1";

    }

    @After
    public void after() {


    }

    // TODO: analyze and refactor/delete test as needed
    //@Test(expected=FatalProcessingException.class)
    public void updateFundingNodeChild_Parent_Not_Found() throws Exception {
        fundingNode.setId(ObjectId.get().toHexString());

        doReturn(null).when(spy).getParentFundingNode(fundingNode.getId());

        spy.updateFundingNodeChild(fundingNode.getId(), fundingNodeChild);

        verify(spy).getParentFundingNode(fundingNode.getId());
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void updateFundingNodeChild() throws Exception {
        List<String> messages = new ArrayList<>();
        FundingNodeChild fundingChild = new FundingNodeChild();
        fundingNode.setId(ObjectId.get().toHexString());
        fundingNodeChild.id = "2";
        fundingNode.children = Arrays.asList(fundingNodeChild, new FundingNodeChild());

        doReturn(fundingNode).when(spy).getParentFundingNode(fundingNodeChild.id);
        doReturn(fundingChild).when(spy).processUpdateFundingNodeChild(any(FundingNode.class),
                any(FundingNodeChild.class), any(List.class));
        doNothing().when(spy).setNodeStatus(any(FundingNodeChild.class));
        doReturn(null).when(processingBalanceFactory).getProcessingBalance(any(FundingNodeChild.class));

        spy.updateFundingNodeChild(fundingNodeChild.id, fundingNodeChild);

        verify(spy).getParentFundingNode(fundingNodeChild.id);
        verify(spy).processUpdateFundingNodeChild(any(FundingNode.class),
                any(FundingNodeChild.class), any(List.class));
        verify(processingBalanceFactory).getProcessingBalance(any(FundingNodeChild.class));
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test(expected=FatalProcessingException.class)
    public void processUpdateFundingNodeChild_Null() {
        fundingNode.setId(ObjectId.get().toHexString());
        fundingNodeChild.children = null;

        spy.processUpdateFundingNodeChild(fundingNode, fundingNodeChild, fundingNode.children);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test(expected=FatalProcessingException.class)
    public void processUpdateFundingNodeChild_Child_Not_Found() {
        fundingNode.setId(ObjectId.get().toHexString());
        fundingNodeChild.children = new ArrayList<>();

        spy.processUpdateFundingNodeChild(fundingNode, fundingNodeChild, fundingNode.children);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void processUpdateFundingNodeChild_Null_Properties() {
        fundingNode.setId(ObjectId.get().toHexString());
        fundingNode.categories = null;
        fundingNode.authorizedOrgs = null;
        FundingNodeChild fundingChild = new FundingNodeChild();
        fundingNodeChild.id = "1";
        fundingChild.id = "2";
        fundingNode.children = Arrays.asList(fundingChild, fundingNodeChild);

        doReturn(null).when(fundingNodeDao).update(any(FundingNode.class));

        spy.processUpdateFundingNodeChild(fundingNode, fundingNodeChild, fundingNode.children);

        verify(fundingNodeDao).update(any(FundingNode.class));
    }

    // TODO: analyze and refactor/delete test as needed
    //Test
    public void processUpdateFundingNodeChild() {
        fundingNode.setId(ObjectId.get().toHexString());
        fundingNode.categories = new ArrayList<>();
        fundingNode.authorizedOrgs = new ArrayList<>();
        FundingNodeChild fundingChild = new FundingNodeChild();
        fundingChild.id = "2";
        fundingNode.children = Arrays.asList(fundingChild, fundingNodeChild);

        doReturn(null).when(fundingNodeDao).update(any(FundingNode.class));

        spy.processUpdateFundingNodeChild(fundingNode, fundingChild, fundingNode.children);

        verify(fundingNodeDao).update(any(FundingNode.class));
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test(expected=FatalProcessingException.class)
    public void createFundingNodeChild_Parent_Not_Found() throws Exception {
        fundingNodeChild.id = "1";

        doReturn(null).when(spy).getParentFundingNode(fundingNode.getId());

        spy.createFundingNodeChild(fundingNode.getId(), fundingNodeChild, null);

        verify(spy).getParentFundingNode(fundingNode.getId());
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test(expected=FundingNodeValidationException.class)
    public void createFundingNodeChild_Child_Validation_Error() throws Exception {
        List<String> messages = new ArrayList<>();
        messages.add("An error message");
        fundingNode.setId(ObjectId.get().toHexString());
        fundingNodeChild.id = "2";

        doReturn(fundingNode).when(spy).getParentFundingNode(fundingNode.getId());

        spy.createFundingNodeChild(fundingNode.getId(), fundingNodeChild, fundingSource);

        verify(spy).getParentFundingNode(fundingNode.getId());
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void createFundingNodeChild() throws Exception {
        List<String> messages = new ArrayList<>();
        FundingNode fundingChild = new FundingNode();
        fundingNode.setId(ObjectId.get().toHexString());
        fundingNode.fundingSourceRefs.add(new FundingSourceRef());
        fundingNode.fundingSourceRefs.get(0).subType = EFundingSourceSubType.WBS;
        fundingNode.fundingSourceRefs.get(0).type = EFundingSourceType.APPROPRIATION;
        fundingNodeChild.id = "2";

        doReturn(fundingNode).when(spy).getParentFundingNode(fundingNode.getId());
        doReturn(fundingChild).when(spy).addChildToFundingNode(any(String.class)
                ,any(FundingNodeChild.class));
        doNothing().when(spy).setNodeStatus(any(FundingNode.class));
        doReturn(null).when(processingBalanceFactory).getProcessingBalance(any(FundingNode.class));

        spy.createFundingNodeChild(fundingNode.getId(), fundingNodeChild, fundingSource);

        verify(spy).getParentFundingNode(fundingNode.getId());
        verify(spy).addChildToFundingNode(any(String.class),
                any(FundingNodeChild.class));
        verify(processingBalanceFactory).getProcessingBalance(any(FundingNode.class));
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test(expected=FatalProcessingException.class)
    public void addChildToFundingNode_Null_AuthorizedOrgs() {
        fundingNode.setId(ObjectId.get().toHexString());
        fundingNode.name = "Test";
        fundingNode.categories = new ArrayList<>();
        fundingNode.authorizedOrgs = null;
        fundingNode.fundingSourceRefs.add(new FundingSourceRef());

        spy.addChildToFundingNode(fundingNode.getId(), fundingNodeChild);
    }

    //@Test(expected=FatalProcessingException.class)
    // TODO: analyze and refactor/delete test as needed
    public void createExpenseCenter_Null_Parent() {
        fundingNodeChild.name = null;
        fundingNodeChild.id = "1";

        when(fundingNodeDao.findById(fundingNodeChild.id)).thenReturn(null);

        spy.addChildToFundingNode(fundingNodeChild.id,fundingNodeChild);

        verify(fundingNodeDao).findById(fundingNodeChild.id);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void createExpenseCenter_With_Null_Children() {
        String id = "1";
        String type = "EXPENSE";
        fundingNodeChild.name = "NewChild";
        fundingNodeChild.id = id;
        fundingNodeChild.children = null;

        FundingNode parent = new FundingNode();
        parent.fundingSourceRefs.add(new FundingSourceRef());

        when(fundingNodeDao.findById(id)).thenReturn(parent);
        doReturn(parent).when(spy).addChildToFundingNode(parent.getId(), fundingNodeChild);

        spy.addChildToFundingNode(id,fundingNodeChild);

        verify(fundingNodeDao).findById(id);
        verify(spy).addChildToFundingNode(parent.getId(), fundingNodeChild);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void getFundingSourceById() {
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void getAllFundingNodeFiscalYears() {
        List<String> nodeIds = new ArrayList<>();

        when(fundingNodeDao.getFiscalYearsByOrgId(nodeIds)).thenReturn(nodeIds);

        spy.getAllFundingNodeFiscalYears(nodeIds);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void getAllFundingNodes() {
        String fiscalYear = "2019";
        List<FundingNode> fundingNodes = new ArrayList<>();
        fundingNodes.add(fundingNode);

        doReturn(fundingNodes).when(fundingNodeDao).findByFundingSourceFiscalYear(anyString(), anyString());
        doNothing().when(spy).setNodeStatus(any(FundingNode.class));
        CurrentUserBtRef ref = new CurrentUserBtRef();
        ref.currentOrgId = "";
        when(requestData.getCurrentUserRef()).thenReturn(ref);
        spy.getAllFundingNodes(fiscalYear);

        verify(fundingNodeDao).findByFundingSourceFiscalYear(anyString(), anyString());
        verify(spy).setNodeStatus(any(FundingNode.class));
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void unwindFundingNode() {
        fundingNode.children = new ArrayList<>();
        FundingNodeChild child = new FundingNodeChild();
        child.children = new ArrayList<>();
        FundingNodeChild subChild = new FundingNodeChild();
        subChild.children = new ArrayList<>();
        child.children.add(subChild);
        fundingNode.children.add(child);

        spy.unwindFundingNode(fundingNode);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void unwindFundingNode_nullChildren() {
        fundingNode.children = null;
        spy.unwindFundingNode(fundingNode);
        verify(spy, times(0)).unwindFundingChild(any(FundingNodeChild.class));
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void unwindFundingNode_emptyChildren() {
        fundingNode.children = new ArrayList<>();
        spy.unwindFundingNode(fundingNode);
        verify(spy, times(0)).unwindFundingChild(any(FundingNodeChild.class));
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void unwindFundingChild_nullChildren() {
        fundingNodeChild = new FundingNodeChild();
        fundingNodeChild.children = null;
        spy.unwindFundingChild(fundingNodeChild);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void unwindFundingChild_emptyChildren() {
        fundingNodeChild = new FundingNodeChild();
        fundingNodeChild.children = new ArrayList<>();
        spy.unwindFundingChild(fundingNodeChild);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void getAllowCreateFundingNodeConfigs() {
        List<FundingNodeConfig> configs = new ArrayList<>();
        String financialSystem = "";
        doReturn(configs).when(fundingNodeConfigDao).getAllowCreateConfigsByFinancialSystem(financialSystem);

        spy.getAllowCreateFundingNodeConfigs(financialSystem);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void getFundingNodeConfigByType_FundingSource() {
        FundingNodeConfig config = new FundingNodeConfig();
        FundingSourceRef fundingSourceRef = new FundingSourceRef();
        fundingSourceRef.financialSystemRef = fundingSource.financialSystemRef;
        fundingSourceRef.type = type;
        fundingSourceRef.subType = subType;

        doReturn(config).when(spy).getFundingNodeConfigByType(financialSystem, type, subType);

        spy.getFundingNodeConfigByType(fundingSourceRef);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void getFundingNodeConfigByType() {
        FundingNodeConfig config = new FundingNodeConfig();
        doReturn(config).when(fundingNodeConfigDao).getFundingNodeConfigByType(financialSystem, type, subType);

        spy.getFundingNodeConfigByType(financialSystem, type, subType);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void getSubTypesByFinancialSystems() {
        List<String> subTypes = new ArrayList<>();
        List<String> financialSystems = new ArrayList<>();
        doReturn(subTypes).when(fundingNodeConfigDao).getSubTypesByFinancialSystems(financialSystems);

        spy.getSubTypesByFinancialSystems(financialSystems);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void getParentProcessingBalance() {
        FundingNode node = new FundingNode();
        ProcessingBalance pb = new ProcessingBalance();
        node.name = "TEST";
        node.setId(ObjectId.get().toHexString());
        FundingSourceRef fsref = new FundingSourceRef();
        node.fundingSourceRefs.add(fsref);
        fsref.endDate = new Date();

        when(fundingNodeDao.getFundingNodeById(node.getId())).thenReturn(node);
        doReturn(pb).when(processingBalanceFactory).getProcessingBalance(any(FundingNode.class));

        spy.getParentProcessingBalance(node.getId());
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void testGetConfigChild() {
        FundingNodeConfig nodeConfig = new FundingNodeConfig();
        String project = "PROJECT";
        String expense = "EXPENSE";

        nodeConfig.children = new ArrayList<>();
        FundingNodeConfigChild child1 = new FundingNodeConfigChild();
        nodeConfig.children.add(child1);
        child1.type = project;
        FundingNodeConfigChild child2 = new FundingNodeConfigChild();
        child1.children = new ArrayList<>();
        child2.type = expense;
        child1.children.add(child2);

        FundingNodeConfigChild resp = spy.getConfigChild(expense, nodeConfig);

        assertNotNull(resp);
        assertEquals(child2, resp);
    }

    //@Test
    // TODO: analyze and refactor/delete test as needed
    public void targetUpdateAllowedTestBalanceBelow() {

        String id = "123";
        MonetaryValue newTarget = new MonetaryValue("321");

        List<FundingNode> nodes = new ArrayList<>();
        FundingNode node = new FundingNode();
        nodes.add(node);
        node.balances.total = newTarget.subtract(1);
        when(spy.getFundingNodesWithFundingSourceId(id)).thenReturn(nodes);

        boolean result = spy.targetUpdateAllowed(id, newTarget);

        assertTrue(result);
    }

    // TODO: analyze and refactor/delete test as needed
    //@Test
    public void targetUpdateAllowedTestBalanceSame() {

        String id = "123";
        MonetaryValue newTarget = new MonetaryValue("321");

        List<FundingNode> nodes = new ArrayList<>();
        FundingNode node = new FundingNode();
        nodes.add(node);
        node.balances.total = newTarget;
        when(spy.getFundingNodesWithFundingSourceId(id)).thenReturn(nodes);

        boolean result = spy.targetUpdateAllowed(id, newTarget);

        assertTrue(result);
    }

    @Test
    public void isWbsResetChildTargetsTest() {
        FundingNode node = new FundingNode();
        FundingNodeChild child1 = new FundingNodeChild();
        node.children.add(child1);
        child1.target = new MonetaryValue("1000");
        FundingNodeChild child2 = new FundingNodeChild();
        node.children.add(child2);
        child2.target = new MonetaryValue("1000");

        node.target = new MonetaryValue("1500");

        boolean val = spy.isWbsResetChildTargets(EFundingSourceSubType.WBS, node);

        assertTrue(val);
    }

    @Test
    public void isWbsResetChildTargetsTest2() {
        FundingNode node = new FundingNode();

        node.target = new MonetaryValue("1500");

        boolean val = spy.isWbsResetChildTargets(EFundingSourceSubType.ADMINISTRATIVE, node);

        assertFalse(val);
    }

    @Test
    public void isWbsResetChildTargetsTest3() {
        FundingNode node = new FundingNode();
        FundingNodeChild child1 = new FundingNodeChild();
        node.children.add(child1);
        child1.target = new MonetaryValue("1000");
        FundingNodeChild child2 = new FundingNodeChild();
        node.children.add(child2);
        child2.target = new MonetaryValue("1000");

        node.target = new MonetaryValue("2500");

        boolean val = spy.isWbsResetChildTargets(EFundingSourceSubType.WBS, node);

        assertFalse(val);
    }

    @Test
    public void isValidCategoryTargetsEqualTest() {
        MonetaryValue target = new MonetaryValue(15);
        List<FundingCategory> categories = new ArrayList<>();
        FundingCategory f1 = new FundingCategory();
        f1.target = new MonetaryValue(10);
        categories.add(f1);
        FundingCategory f2 = new FundingCategory();
        f2.target = new MonetaryValue(5);
        categories.add(f2);
        boolean val = spy.isValidCategoryTargets(target, categories);

        assertTrue(val);
    }

    @Test
    public void isValidCategoryTargetsLessTest() {
        MonetaryValue target = new MonetaryValue(15);
        List<FundingCategory> categories = new ArrayList<>();
        FundingCategory f1 = new FundingCategory();
        f1.target = new MonetaryValue(10);
        categories.add(f1);
        FundingCategory f2 = new FundingCategory();
        f2.target = new MonetaryValue(2);
        categories.add(f2);
        boolean val = spy.isValidCategoryTargets(target, categories);

        assertTrue(val);
    }

    @Test
    public void isValidCategoryTargetsMoreTest() {
        MonetaryValue target = new MonetaryValue(15);
        List<FundingCategory> categories = new ArrayList<>();
        FundingCategory f1 = new FundingCategory();
        f1.target = new MonetaryValue(10);
        categories.add(f1);
        FundingCategory f2 = new FundingCategory();
        f2.target = new MonetaryValue(10);
        categories.add(f2);
        boolean val = spy.isValidCategoryTargets(target, categories);

        assertFalse(val);
    }
}