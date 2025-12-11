package logicole.servers.finance.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.BalancesDifferences;
import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.FinanceDecision;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.datamodels.finance.response.ResponseGroup;
import logicole.common.general.exception.FinanceUpdateException;
import logicole.common.general.util.CdiUtil;
import logicole.common.general.util.DateUtil;
import logicole.common.general.util.ObjectMapper;
import logicole.servers.finance.dao.FinanceDecisionDao;
import logicole.servers.finance.dao.FundingNodeDao;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.MockitoJUnitRunner;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

@RunWith(MockitoJUnitRunner.class)
public class FinanceProcessingManagerTest {

    @Mock
    private FinanceDecisionDao financeDecisionDao;
    @Mock
    private FinanceAdminManager financeAdminManager;
    @Mock
    private CdiUtil cdiUtil;
    @Mock
    private DecisionManager decisionManager;
    @Mock
    private FundingNodeDao fundingNodeDao;
    @Mock
    private ObjectMapper mapper;

    private DateUtil dateUtil = new DateUtil();

    @InjectMocks
    @Spy
    private FinanceProcessingManager financeProcessingManager;

    @Test
    public void checkForNegativeFundsNotificationTest0() {
        List<ResponseGroup> list = new ArrayList<>();
        ResponseGroup grp1 = new ResponseGroup();
        list.add(grp1);
        Balances bal1 = new Balances();
        bal1.total = new MonetaryValue(5d);
        ProcessingBalance processingBalance = new ProcessingBalance();
        processingBalance.fundingNode = new FundingNode();
        processingBalance.fundingNode.balances = bal1;
        List<ProcessingBalance> balances = new ArrayList<>();
        balances.add(processingBalance);
        grp1.endingBalances = balances;

        FundingNodeRef node1 = new FundingNodeRef();
        grp1.fundingNodeRef = node1;
        node1.target = new MonetaryValue(5d);

        ResponseGroup grp2 = new ResponseGroup();
        list.add(grp2);
        Balances bal2 = new Balances();
        bal2.total = new MonetaryValue(4d);
        ProcessingBalance processingBalance2 = new ProcessingBalance();
        processingBalance2.fundingNode = new FundingNode();
        processingBalance2.fundingNode.balances = bal2;
        List<ProcessingBalance> balances2 = new ArrayList<>();
        balances2.add(processingBalance2);
        grp2.endingBalances = balances2;
        FundingNodeRef node2 = new FundingNodeRef();
        grp2.fundingNodeRef = node2;
        node2.target = new MonetaryValue(5d);

        ResponseGroup grp3 = new ResponseGroup();
        list.add(grp3);
        Balances bal3 = new Balances();
        bal3.total = new MonetaryValue(6d);
        ProcessingBalance processingBalance3 = new ProcessingBalance();
        processingBalance3.fundingNode = new FundingNode();
        processingBalance3.fundingNode.balances = bal3;
        List<ProcessingBalance> balances3 = new ArrayList<>();
        balances3.add(processingBalance3);
        grp3.endingBalances = balances3;
        FundingNodeRef node3 = new FundingNodeRef();
        grp3.fundingNodeRef = node3;
        node3.target = new MonetaryValue(5d);

        List<FundingNodeRef> refs = financeProcessingManager.checkForNegativeFundsNotification(list);

        assertNotNull(refs);
        assertEquals(1, refs.size());
    }

    @Test
    public void statusIsValidActiveTest() {
        FinanceItem item = new FinanceItem();
        FinanceDecision decision = new FinanceDecision();
        FundingNodeChild childNode = new FundingNodeChild();
        childNode.setStatus(EFundingStatus.ACTIVE);

        boolean retVal = financeProcessingManager.statusIsValid(item, decision,childNode);

        assertTrue(retVal);
    }

    @Test
    public void statusIsValidClosedTest() {
        FinanceItem item = new FinanceItem();
        FinanceDecision decision = new FinanceDecision();
        FundingNodeChild childNode = new FundingNodeChild();
        decision.allowActionAfterClosed = false;
        childNode.closedDate = dateUtil.manipulateDate(Calendar.MONTH, -1);

        boolean retVal = financeProcessingManager.statusIsValid(item, decision,childNode);

        assertFalse(retVal);

        decision.allowActionAfterClosed = true;
        retVal = financeProcessingManager.statusIsValid(item, decision,childNode);
        assertTrue(retVal);
    }

    @Test
    public void statusIsValidExpiredTest() {
        FinanceItem item = new FinanceItem();
        FinanceDecision decision = new FinanceDecision();
        FundingNodeChild childNode = new FundingNodeChild();
        decision.allowActionAfterExpired = false;
        childNode.expiredDate = dateUtil.manipulateDate(Calendar.MONTH, -1);

        boolean retVal = financeProcessingManager.statusIsValid(item, decision,childNode);

        assertFalse(retVal);

        decision.allowActionAfterExpired = true;
        retVal = financeProcessingManager.statusIsValid(item, decision,childNode);
        assertTrue(retVal);
    }

    //////////////////////////////
    //Expense category fail
    @Test
    public void statusIsValidRetiredTest() {
        FinanceItem item = new FinanceItem();
        FinanceDecision decision = new FinanceDecision();
        FundingNodeChild childNode = new FundingNodeChild();
        decision.allowActionAfterRetired = false;
        childNode.retiredDate = new Date();

        boolean retVal = financeProcessingManager.statusIsValid(item, decision,childNode);

        assertFalse(retVal);

        decision.allowActionAfterRetired = true;
        retVal = financeProcessingManager.statusIsValid(item, decision,childNode);
        assertTrue(retVal);
    }

    //Expense category pass
    @Test(expected = FinanceUpdateException.class)
    public void validateAvailableBalanceChildCategoryFail() {

        FundingNodeChild childNode = new FundingNodeChild();
        FundingNode parentNode = new FundingNode();
        BalancesDifferences diff = new BalancesDifferences();
        FundingCategory modifiedChildCat = new FundingCategory();
        modifiedChildCat.balances.availableBalance = new MonetaryValue(-1);
        modifiedChildCat.target = new MonetaryValue(1);
        List<FundingCategory> childCategories = new ArrayList<>();
        childCategories.add(modifiedChildCat);
        childNode.categories = childCategories;

        FundingCategory diffCats = new FundingCategory();
        List<FundingCategory> diffChildCategories = new ArrayList<>();
        diffChildCategories.add(diffCats);
        diff.childCategories = diffChildCategories;

        Mockito.doReturn(modifiedChildCat).when(financeProcessingManager).getModifiedCategoryWithLowestAvailableBalance(childCategories, diffChildCategories);

        financeProcessingManager.validateAvailableBalance(childNode, parentNode, diff);

    }

    //Expense fail
    @Test(expected = FinanceUpdateException.class)
    public void validateAvailableBalanceChildFail() {

        FundingNodeChild childNode = new FundingNodeChild();
        FundingNode parentNode = new FundingNode();
        BalancesDifferences diff = new BalancesDifferences();
        FundingCategory modifiedChildCat = new FundingCategory();
        modifiedChildCat.balances.availableBalance = new MonetaryValue(-1);
        modifiedChildCat.target = MonetaryValue.ZERO;
        List<FundingCategory> childCategories = new ArrayList<>();
        childCategories.add(modifiedChildCat);
        childNode.categories = childCategories;
        childNode.target = new MonetaryValue(1);
        childNode.balances.availableBalance = new MonetaryValue(-1);

        FundingCategory diffCats = new FundingCategory();
        List<FundingCategory> diffChildCategories = new ArrayList<>();
        diffChildCategories.add(diffCats);
        diff.childCategories = diffChildCategories;

        Mockito.doReturn(modifiedChildCat).when(financeProcessingManager).getModifiedCategoryWithLowestAvailableBalance(childCategories, diffChildCategories);

        financeProcessingManager.validateAvailableBalance(childNode, parentNode, diff);

    }

    //Expense pass
    @Test
    public void validateAvailableBalanceChildPass() {

        FundingNodeChild childNode = new FundingNodeChild();
        FundingNode parentNode = new FundingNode();
        BalancesDifferences diff = new BalancesDifferences();
        FundingCategory modifiedChildCat = new FundingCategory();
        modifiedChildCat.balances.availableBalance = new MonetaryValue(1);
        modifiedChildCat.target = new MonetaryValue(1);
        List<FundingCategory> childCategories = new ArrayList<>();
        childCategories.add(modifiedChildCat);
        childNode.categories = childCategories;

        FundingCategory diffCats = new FundingCategory();
        List<FundingCategory> diffChildCategories = new ArrayList<>();
        diffChildCategories.add(diffCats);
        diff.childCategories = diffChildCategories;

        Mockito.doReturn(modifiedChildCat).when(financeProcessingManager).getModifiedCategoryWithLowestAvailableBalance(childCategories, diffChildCategories);

        financeProcessingManager.validateAvailableBalance(childNode, parentNode, diff);

    }

    //Project category fail
    @Test(expected = FinanceUpdateException.class)
    public void validateAvailableBalanceParentCategoryFail() {

        FundingNodeChild childNode = new FundingNodeChild();
        BalancesDifferences diff = new BalancesDifferences();
        FundingCategory modifiedChildCat = new FundingCategory();
        modifiedChildCat.balances.availableBalance = new MonetaryValue(-1);
        modifiedChildCat.target = MonetaryValue.ZERO;
        List<FundingCategory> childCategories = new ArrayList<>();
        childCategories.add(modifiedChildCat);
        childNode.categories = childCategories;

        FundingNode parentNode = new FundingNode();
        FundingCategory modifiedParentCat = new FundingCategory();
        modifiedParentCat.balances.availableBalance = new MonetaryValue(-1);
        modifiedParentCat.target = new MonetaryValue(-1);
        List<FundingCategory> parentCategories = new ArrayList<>();
        parentCategories.add(modifiedParentCat);
        parentNode.categories = parentCategories;

        FundingCategory diffCats = new FundingCategory();
        List<FundingCategory> diffChildCategories = new ArrayList<>();
        diffChildCategories.add(diffCats);
        diff.childCategories = diffChildCategories;
        List<FundingCategory> diffParetCategories = new ArrayList<>();
        diffParetCategories.add(diffCats);
        diff.parentCategories = diffParetCategories;

        Mockito.doReturn(modifiedChildCat).when(financeProcessingManager).getModifiedCategoryWithLowestAvailableBalance(childCategories, diffChildCategories);
        Mockito.doReturn(modifiedParentCat).when(financeProcessingManager).getModifiedCategoryWithLowestAvailableBalance(parentCategories, diffChildCategories);

        financeProcessingManager.validateAvailableBalance(childNode, parentNode, diff);

    }

    //Project category pass
    @Test
    public void validateAvailableBalanceParentCategoryPass() {

        FundingNodeChild childNode = new FundingNodeChild();
        BalancesDifferences diff = new BalancesDifferences();
        FundingCategory modifiedChildCat = new FundingCategory();
        modifiedChildCat.balances.availableBalance = new MonetaryValue(-1);
        modifiedChildCat.target = MonetaryValue.ZERO;
        List<FundingCategory> childCategories = new ArrayList<>();
        childCategories.add(modifiedChildCat);
        childNode.categories = childCategories;

        FundingNode parentNode = new FundingNode();
        FundingCategory modifiedParentCat = new FundingCategory();
        modifiedParentCat.balances.availableBalance = new MonetaryValue(1);
        modifiedParentCat.target = new MonetaryValue(1);
        List<FundingCategory> parentCategories = new ArrayList<>();
        parentCategories.add(modifiedParentCat);
        parentNode.categories = parentCategories;

        FundingCategory diffCats = new FundingCategory();
        List<FundingCategory> diffChildCategories = new ArrayList<>();
        diffChildCategories.add(diffCats);
        diff.childCategories = diffChildCategories;
        List<FundingCategory> diffParetCategories = new ArrayList<>();
        diffParetCategories.add(diffCats);
        diff.parentCategories = diffParetCategories;

        Mockito.doReturn(modifiedChildCat).when(financeProcessingManager).getModifiedCategoryWithLowestAvailableBalance(childCategories, diffChildCategories);
        Mockito.doReturn(modifiedParentCat).when(financeProcessingManager).getModifiedCategoryWithLowestAvailableBalance(parentCategories, diffChildCategories);

        financeProcessingManager.validateAvailableBalance(childNode, parentNode, diff);

    }
    //Project fail
    @Test(expected = FinanceUpdateException.class)
    public void validateAvailableBalanceParentFail() {

        FundingNodeChild childNode = new FundingNodeChild();
        BalancesDifferences diff = new BalancesDifferences();
        FundingCategory modifiedChildCat = new FundingCategory();
        modifiedChildCat.balances.availableBalance = new MonetaryValue(-1);
        modifiedChildCat.target = MonetaryValue.ZERO;
        List<FundingCategory> childCategories = new ArrayList<>();
        childCategories.add(modifiedChildCat);
        childNode.categories = childCategories;

        FundingNode parentNode = new FundingNode();
        parentNode.balances.availableBalance = new MonetaryValue(-1);
        parentNode.target = new MonetaryValue(1);
        FundingCategory modifiedParentCat = new FundingCategory();
        modifiedParentCat.balances.availableBalance = MonetaryValue.ZERO;
        modifiedParentCat.target = MonetaryValue.ZERO;
        List<FundingCategory> parentCategories = new ArrayList<>();
        parentCategories.add(modifiedParentCat);
        parentNode.categories = parentCategories;

        FundingCategory diffCats = new FundingCategory();
        List<FundingCategory> diffChildCategories = new ArrayList<>();
        diffChildCategories.add(diffCats);
        diff.childCategories = diffChildCategories;
        List<FundingCategory> diffParetCategories = new ArrayList<>();
        diffParetCategories.add(diffCats);
        diff.parentCategories = diffParetCategories;

        Mockito.doReturn(modifiedChildCat).when(financeProcessingManager).getModifiedCategoryWithLowestAvailableBalance(childCategories, diffChildCategories);
        Mockito.doReturn(modifiedParentCat).when(financeProcessingManager).getModifiedCategoryWithLowestAvailableBalance(parentCategories, diffChildCategories);

        financeProcessingManager.validateAvailableBalance(childNode, parentNode, diff);

    }

    //Project pass
    @Test
    public void validateAvailableBalanceParentPass() {

        FundingNodeChild childNode = new FundingNodeChild();
        BalancesDifferences diff = new BalancesDifferences();
        FundingCategory modifiedChildCat = new FundingCategory();
        modifiedChildCat.balances.availableBalance = new MonetaryValue(-1);
        modifiedChildCat.target = MonetaryValue.ZERO;
        List<FundingCategory> childCategories = new ArrayList<>();
        childCategories.add(modifiedChildCat);
        childNode.categories = childCategories;

        FundingNode parentNode = new FundingNode();
        parentNode.balances.availableBalance = new MonetaryValue(1);
        parentNode.target = new MonetaryValue(1);
        FundingCategory modifiedParentCat = new FundingCategory();
        modifiedParentCat.balances.availableBalance = MonetaryValue.ZERO;
        modifiedParentCat.target = MonetaryValue.ZERO;
        List<FundingCategory> parentCategories = new ArrayList<>();
        parentCategories.add(modifiedParentCat);
        parentNode.categories = parentCategories;

        FundingCategory diffCats = new FundingCategory();
        List<FundingCategory> diffChildCategories = new ArrayList<>();
        diffChildCategories.add(diffCats);
        diff.childCategories = diffChildCategories;
        List<FundingCategory> diffParetCategories = new ArrayList<>();
        diffParetCategories.add(diffCats);
        diff.parentCategories = diffParetCategories;

        Mockito.doReturn(modifiedChildCat).when(financeProcessingManager).getModifiedCategoryWithLowestAvailableBalance(childCategories, diffChildCategories);
        Mockito.doReturn(modifiedParentCat).when(financeProcessingManager).getModifiedCategoryWithLowestAvailableBalance(parentCategories, diffChildCategories);

        financeProcessingManager.validateAvailableBalance(childNode, parentNode, diff);

    }


}
