package logicole.servers.finance;

import logicole.apis.finance.IFinanceAdminMicroserviceApi;
import logicole.common.datamodels.assemblage.AssemblageFinanceData;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.finance.AuthorizedOrg;
import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeBalance;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.FundingNodeDTO;
import logicole.common.datamodels.finance.FundingSourceContinuation;
import logicole.common.datamodels.finance.FundingSourceFieldConfig;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceWrapper;
import logicole.common.datamodels.finance.output.AuthorizedNode;
import logicole.common.datamodels.finance.referencedata.BudgetLineItem;
import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.referencedata.FunctionalArea;
import logicole.common.datamodels.finance.referencedata.FundCode;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.servers.servers.Microservice;
import logicole.servers.finance.business.FinanceAdminManager;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import logicole.servers.finance.business.FundingNodeManager;
import logicole.servers.finance.business.FundingSourceContinuationManager;
import logicole.servers.finance.business.FundingSourceManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class FinanceAdminMicroservice extends Microservice implements IFinanceAdminMicroserviceApi {
    @Inject
    private FinanceAdminManager financeAdminManager;
    @Inject
    private FundingNodeManager fundingNodeManager;
    @Inject
    private FundingSourceManager fundingSourceManager;
    @Inject
    private FundingSourceContinuationManager fundingSourceContinuationManager;
    @Inject
    private FinanceCommonUtil financeCommonUtil;

    public FinanceAdminMicroservice() {
        super("Finance Admin");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = financeAdminManager;
    }

    @Override
    public String getCurrentFiscalYear() {
        return financeCommonUtil.getCurrentFiscalYear();
    }

    @Override
    public List<FundingSourceFieldConfig> getFinancialSystemFieldConfigListByType(String financialSystemId, String fieldType) {
        return fundingSourceManager.getFinancialSystemFieldConfigListByType(financialSystemId, fieldType);
    }

    @Override
    public List<FundingSourceFieldConfig> getFinancialSystemFieldConfigList(String financialSystemId) {
        return fundingSourceManager.getFinancialSystemFieldConfigList(financialSystemId);
    }

    @Override
    public FinancialSystem getFinancialSystemById(String financialSystemId) {
        return financeAdminManager.getFinancialSystemById(financialSystemId);
    }

    @Override
    public List<String> getSubAllocationHoldersBySiteFundCode(
            String orgId, String financialSystem, String mainAccountCode, String fiscalYear, Integer duration, String fundCode)
            {
        return financeAdminManager.getSubAllocationHoldersBySiteFundCode(
                orgId, financialSystem, mainAccountCode, fiscalYear, duration, fundCode);
    }

    @Override
    public List<FunctionalArea> getFunctionalAreasByFinancialSystem(String financialSystemId) {
        return financeAdminManager.getFunctionalAreasByFinancialSystem(financialSystemId);
    }

    @Override
    public List<FundCode> getFundCodesByFinancialSystem(String financialSystemId) {
        return financeAdminManager.getFundCodesByFinancialSystem(financialSystemId);
    }

    @Override
    public List<String> getFundCodesBySiteMac(String orgId, String financialSystem,
                                                String mainAccountCode, String fiscalYear, Integer duration)
            {
        return financeAdminManager.getFundCodesBySiteMac(orgId, financialSystem, mainAccountCode, fiscalYear, duration);
    }

    @Override
    public List<String> getMainAccountCodesBySite(String orgId, String financialSystem) {
        return financeAdminManager.getMainAccountCodesBySite(orgId, financialSystem);
    }

    @Override
    public List<FundingCategory> getCommodityCodesByFinancialSystem(String financialSystemId) {
        return financeAdminManager.getFundingCategoriesByFinancialSystem(financialSystemId);
    }

    @Override
    public List<CommodityCode> getCommodityByFinancialSystemType(String financialSystemId,String commodityType) {
        return financeAdminManager.getCommodityByFinancialSystemType(financialSystemId, commodityType);
    }

    @Override
    public List<CommodityCodeRef> getCommodityCodeRefsByTransportation(String financialSystemId) {
        return financeAdminManager.getCommodityCodeRefsByTransportation(financialSystemId);
    }

    @Override
    public FundingSourceContinuation clearFundingSourceContinuation(FundingSourceContinuation fundingSourceContinuation) {
        return fundingSourceContinuationManager.clearFundingSourceContinuation(fundingSourceContinuation);
    }

    @Override
    public FundingSourceContinuation createFundingSourceContinuation(
            String type,
            FundingSourceContinuation fundingSourceContinuation) {
        return fundingSourceContinuationManager.createFundingSourceContinuation(type, fundingSourceContinuation);
    }

    @Override
    public FundingSourceContinuation extendFundingSourceContinuation(
            String type,
            String priorFundingSourceContinuationId,
            FundingSourceContinuation fundingSourceContinuation) {
        return fundingSourceContinuationManager.extendFundingSourceContinuation(type, priorFundingSourceContinuationId, fundingSourceContinuation);
    }

    @Override
    public FundingSourceContinuation getActiveFundingSourceContinuation() {
        return fundingSourceContinuationManager.getActiveFundingSourceContinuation();
    }

    @Override
    public List<FundingSourceContinuation> getFundingSourceContinuations() {
        return fundingSourceContinuationManager.getFundingSourceContinuations();
    }

    @Override
    public FundingSourceContinuation updateFundingSourceContinuation(FundingSourceContinuation fundingSourceContinuation) {
        return fundingSourceContinuationManager.updateFundingSourceContinuation(fundingSourceContinuation);
    }

    @Override
    public List<String> getMainAccountTypesBySiteMac(String orgId, String financialSystemId, String mainAccountCode)
            {
        return financeAdminManager.getMainAccountTypesBySiteMac(orgId, financialSystemId, mainAccountCode);
    }

    @Override
    public List<Integer> getDurationsBySiteMac(String orgId, String financialSystemId, String mainAccountCode)
            {
        return financeAdminManager.getDurationsBySiteMac(orgId, financialSystemId, mainAccountCode);
    }

    @Override
    public FundingSource createFundingSource(FundingSourceWrapper wrapper) {
        return fundingSourceManager.createFundingSource(wrapper);
    }

    @Override
    public FundingSource updateFundingSource(FundingSourceWrapper wrapper) {
        return fundingSourceManager.updateFundingSource(wrapper);
    }

    @Override
    public FundingSourceWrapper getNewFundingSource(String financialSystemId, EFundingSourceType type, EFundingSourceSubType subType) {
        return fundingSourceManager.getNewFundingSource(financialSystemId, type, subType);
    }

    @Override
    public FundingSourceWrapper getFundingSourceById(String id) {
        return fundingSourceManager.getFundingSourceById(id);

    }

    @Override
    public List<String> getAllFundingSourceFiscalYears(List<String> owingOrgIds) {
        return fundingSourceManager.getAllFundingSourceFiscalYears(owingOrgIds);
    }

    @Override
    public List<FundingSource> getAllFundingSources(String fiscalYear) {
        return fundingSourceManager.getAllFundingSources(fiscalYear);
    }

    @Override
    public List<FundingNode> getFundingNodesByFundingSource(String id) {
        return fundingNodeManager.getFundingNodesWithFundingSourceId(id);
    }

    @Override
    public ProcessingBalance getFundingNodeById(String id) {
        return fundingNodeManager.getFundingNodeById(id);

    }

    @Override
    public List<ProcessingBalance> getFundingNodeChildren(String id) {
        return fundingNodeManager.getFundingNodeChildren(id);

    }

    @Override
    public ProcessingBalance getParentProcessingBalance(String childId) {
        return fundingNodeManager.getParentProcessingBalance(childId);

    }

    @Override
    public List<FundingNodeConfig> getAllowCreateFundingNodeConfigs(String financialSystem) {
        return fundingNodeManager.getAllowCreateFundingNodeConfigs(financialSystem);
    }

    @Override
    public FundingNodeConfig getFundingNodeConfigByType(String financialSystemId, EFundingSourceType type, EFundingSourceSubType subType) {
        return fundingNodeManager.getFundingNodeConfigByType(financialSystemId, type, subType);
    }

    @Override
    public List<String> getSubTypesByFinancialSystems(List<String> financialSystems) {
        return fundingNodeManager.getSubTypesByFinancialSystems(financialSystems);

    }

    @Override
    public ProcessingBalance updateFundingNode(FundingNode node) {
        return fundingNodeManager.createOrUpdateFundingNode(node, null, false);
    }

    @Override
    public ProcessingBalance createFundingNodeChild(String id, FundingNodeChild node) {
        return fundingNodeManager.createFundingNodeChild(id, node, null);
    }

    @Override
    public ProcessingBalance updateFundingNodeChild(String id, FundingNodeChild node) {
        return fundingNodeManager.updateFundingNodeChild(id, node);
    }

    @Override
    public FundingNode addChildToFundingNode(String id, FundingNodeChild node) {
        return fundingNodeManager.addChildToFundingNode(id, node);
    }

    @Override
    public List<ProcessingBalance> getFundingNodesByBuyer(String id) {
        return fundingNodeManager.getFundingNodesByBuyer(id);
    }

    @Override
    public FundingNode removeBuyerFromFund(String fundParentId, String buyerId) {
        return fundingNodeManager.removeBuyerFromFund(fundParentId, buyerId);
    }

    @Override
    public List<String> getAllFundingNodeFiscalYears(List<String> nodes) {
        return fundingNodeManager.getAllFundingNodeFiscalYears(nodes); }

    @Override
    public List<FundingNode> getAllFundingNodes(String fiscalYear) {
        return fundingNodeManager.getAllFundingNodes(fiscalYear); }

    public FundingNode updateBuyer(@QueryParam("id") String id, AuthorizedOrg buyer) {
        return fundingNodeManager.updateBuyer(id, buyer);
    }

    @Override
    public List<AuthorizedNode> getAuthorizedNodes(String organizationNodeId) {
        return fundingNodeManager.getExpenseCenters(organizationNodeId);
    }

    @Override
    public List<AuthorizedNode> getAuthorizedNodes(String organizationNodeId, String financialSystemId, CommodityCodeRef commodityCodeRef) {
        return fundingNodeManager.getExpenseCenters(organizationNodeId, financialSystemId, commodityCodeRef);
    }

    @Override
    public AuthorizedNode getDefaultAuthorizedNode(String organizationNodeId) {

        return fundingNodeManager.getDefaultExpenseCenter(organizationNodeId);
    }

    @Override
    public FundingNode setDefaultFund(String orgId, String fundingChildId, String resetFlag) {

        return fundingNodeManager.setDefaultFund(orgId, fundingChildId, resetFlag);

    }

    @Override
    public List<FundingNode> getNewChildFundingNodes(String parentNodeId, int size) {

        return fundingNodeManager.getNewFilteredChildFundingNodes(parentNodeId, size);
    }

    @Override
    public List<String> getExistingProjectOrgs(String parentNodeId) {
        return financeAdminManager.getExistingProjectOrgs(parentNodeId);
    }

    @Override
    public ProcessingBalance getNewParentNode(String fundingSourceId) {
        return financeAdminManager.getNewParentNode(fundingSourceId);
    }

    @Override
    public ProcessingBalance retireFund(FundingNode node) {
        return fundingNodeManager.retireFund(node);
    }

    @Override
    public ProcessingBalance unretireFund(FundingNode node) {
        return fundingNodeManager.unretireFund(node);
    }

    @Override
    public FundingSource retireFundingSource(String id) {
        FundingSource fundingSource = fundingSourceManager.updateFundingSourceStatus(id, EFundingStatus.RETIRED);
        fundingNodeManager.updateFundStatusById(id, EFundingStatus.RETIRED);
        return fundingSource;
    }

    @Override
    public FundingSource unRetireFundingSource(String id) {
        return fundingSourceManager.unRetireFundingSource(id);
    }

    @Override
    public FundingSource expireFundingSource(String id) {
        FundingSource fundingSource = fundingSourceManager.updateFundingSourceStatus(id, EFundingStatus.EXPIRED);
        fundingNodeManager.updateFundStatusById(id, EFundingStatus.EXPIRED);
        return fundingSource;
    }

    @Override
    public boolean checkFundingSourceIsDuplicate(FundingSource fundingSource) {
        return !fundingSourceManager.checkIsDuplicate(fundingSource);
    }

    @Override
    public List<BusinessEventHistory> getBusinessEventHistory(String searchString) {
        return fundingSourceManager.searchBusinessEventHistory(searchString);
    }

    @Override
    public BudgetLineItem getBudgetLineItemByCode(String code) {
        return financeAdminManager.getBudgetLineItemByCode(code);
    }

    @Override
    public BudgetLineItem getBudgetLineItemById(String budgetLineItemId) {
        return financeAdminManager.getBudgetLineItemById(budgetLineItemId);
    }

    @Override
    public List<FundingNodeDTO> getMemorandumFunds(String organizationNodeId) {
        return financeAdminManager.getMemorandumFunds(organizationNodeId);
    }

    @Override
    public List<FundingNode> getFundingNodesByOrgId(String orgId) {
        return fundingNodeManager.getFundingNodesByOrgId(orgId);
    }

    @Override
    public List<FundingNode> getFundingNodesByOrgAndCostCenter(String orgId, String costCenter) {
        return fundingNodeManager.getFundingNodesByOrgAndCostCenter(orgId, costCenter);
    }

    @Override
    public FundingNode getFundingNodeOnly(String id) {
        return fundingNodeManager.getFundingNodeOnly(id);
    }

    @Override
    public List<AssemblageFinanceData> getAssemblageFinanceData(String organizationId, boolean isLog) {
        return fundingNodeManager.getAssemblageFinanceData(organizationId, isLog);
    }

    @Override
    public List<FundingNodeBalance> getBalancesByChildId(List<String> fundingNodeChildIds) {
        return financeAdminManager.getBalancesByChildId(fundingNodeChildIds);
    }

}
