package logicole.servers.finance.business;

import logicole.common.datamodels.finance.AuthorizedOrg;
import logicole.common.datamodels.finance.EFundingNodeType;
import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeBalance;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeDTO;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.referencedata.BudgetLineItem;
import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.referencedata.FunctionalArea;
import logicole.common.datamodels.finance.referencedata.FundCode;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.referencedata.MainAccountCode;
import logicole.common.datamodels.finance.referencedata.MainAccountTemplate;
import logicole.common.datamodels.finance.referencedata.MainAccountType;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.order.order.OrderInformationRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.servers.business.BaseManager;
import logicole.servers.finance.business.balance.ProcessingBalanceFactory;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import logicole.servers.finance.dao.BudgetLineItemDao;
import logicole.servers.finance.dao.CommodityCodeDao;
import logicole.servers.finance.dao.FinancialSystemDao;
import logicole.servers.finance.dao.FunctionalAreaDao;
import logicole.servers.finance.dao.FundCodeDao;
import logicole.servers.finance.dao.FundingNodeDao;
import logicole.servers.finance.dao.FundingSequencesDao;
import logicole.servers.finance.dao.FundingSourceDao;
import logicole.servers.finance.dao.MainAccountCodeDao;
import logicole.servers.finance.dao.MainAccountTemplateDao;
import logicole.servers.finance.dao.MainAccountTypeDao;
import logicole.servers.finance.dao.outputdata.ObligationDao;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

@ApplicationScoped
public class FinanceAdminManager extends BaseManager {

    @Inject
    private FinanceCommonUtil financeCommonUtil;
    @Inject
    private CommodityCodeDao commodityCodeDao;
    @Inject
    private FinancialSystemDao financialSystemDao;
    @Inject
    private BudgetLineItemDao budgetLineItemDao;
    @Inject
    private FunctionalAreaDao functionalAreaDao;
    @Inject
    private FundCodeDao fundCodeDao;
    @Inject
    private FundingNodeDao fundingNodeDao;
    @Inject
    private FundingSourceDao fundingSourceDao;
    @Inject
    private FundingSequencesDao fundingSequencesDao;
    @Inject
    private MainAccountCodeDao mainAccountCodeDao;
    @Inject
    private MainAccountTemplateDao mainAccountTemplateDao;
    @Inject
    private MainAccountTypeDao mainAccountTypeDao;
    @Inject
    private ProcessingBalanceFactory processingBalanceFactory;
    @Inject
    private PurchaseCardRegisterManager purchaseCardRegisterManager;
    @Inject
    private FinanceReferenceDataManager financeReferenceDataManager;
    @Inject
    private FundingNodeManager fundingNodeManager;
    @Inject
    private ObligationDao obligationDao;

    @PostConstruct
    public void postConstruct() {
        baseMongoDao = financialSystemDao;
        setDatabaseProperties("finance");
    }

    public List<MainAccountTemplate> getMacTemplatesByDuration(String orgId, String financialSystem,
                                                               String mainAccountCode, Integer duration) {
        return mainAccountTemplateDao.getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);
    }

    public List<String> getSubAllocationHoldersBySiteFundCode(String orgId, String financialSystem,
                                                              String mainAccountCode, String fiscalYear,
                                                              Integer duration, String fundCode) {
        List<String> subAllocationHolders = new ArrayList<>();
        List<? extends MainAccountTemplate> templates =
                getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        for (MainAccountTemplate template : templates) {
            if (!subAllocationHolders.contains(template.subAllocationHolderRef.code) &&
                    ((template.fiscalYear == null || template.fiscalYear.equals("") || template.fiscalYear.equals("0"))
                            || template.fiscalYear.equals(fiscalYear)) && template.fundCodeRef.code.equals(fundCode)) {
                subAllocationHolders.add(template.subAllocationHolderRef.code);
            }
        }

        return subAllocationHolders;
    }

    public List<FundCode> getFundCodesByFinancialSystem(String financialSystemId) {
        return fundCodeDao.findByFinancialSystem(financialSystemId);
    }

    public List<String> getFundCodesBySiteMac(String orgId, String financialSystem, String mainAccountCode,
                                              String fiscalYear, Integer duration) {
        List<String> fundCodes = new ArrayList<>();
        List<MainAccountTemplate> templates =
                mainAccountTemplateDao.getMacTemplatesByDuration(orgId, financialSystem, mainAccountCode, duration);

        for (MainAccountTemplate template : templates) {
            if (!fundCodes.contains(template.fundCodeRef.code) &&
                    ((template.fiscalYear == null || template.fiscalYear.equals("") || template.fiscalYear.equals("0"))
                            || template.fiscalYear.equals(fiscalYear))) {
                fundCodes.add(template.fundCodeRef.code);
            }
        }
        return fundCodes;
    }

    public MainAccountCode getMainAccountByCode(String code) {
        List<MainAccountCode> list = mainAccountCodeDao.findByCode(code);
        MainAccountCode mainAccountCode = null;
        if (list.size() == 1) {
            mainAccountCode = list.get(0);
        }
        return mainAccountCode;
    }

    public List<String> getMainAccountCodesBySite(String orgId, String financialSystem) {
        List<MainAccountTemplate> templates = mainAccountTemplateDao.getMainAccountCodesBySite(orgId, financialSystem);
        List<String> codes = new ArrayList<>();
        for (MainAccountTemplate template : templates) {
            codes.add(template.mainAccountRef.code);
        }
        return codes;
    }

    public List<FundingCategory> getFundingCategoriesByFinancialSystem(String financialSystemId) {
        List<FundingCategory> retval = new ArrayList<>();
        List<String> codesAdded = new ArrayList<>();
        List<CommodityCode> financialCommodityCodes = commodityCodeDao.getCommodityByFinancialSystem(financialSystemId);

        for (CommodityCode commodityCode : financialCommodityCodes) {
            if (!codesAdded.contains(commodityCode.code)) {
                codesAdded.add(commodityCode.code);
                FundingCategory newCategory = new FundingCategory(commodityCode);
                retval.add(newCategory);
            }
        }

        return retval;
    }

    public List<CommodityCode> getCommodityByFinancialSystemType(String financialSystemId, String commodityType) {
        return commodityCodeDao.getCommodityByFinancialSystemType(financialSystemId, commodityType);
    }

    public List<CommodityCodeRef> getCommodityCodeRefsByTransportation(String financialSystemId) {
        return commodityCodeDao.getCommodityCodeRefsByTransportation(financialSystemId);
    }

    public List<String> getMainAccountTypesBySiteMac(String orgId, String financialSystemId, String mainAccountCode) {
        List<Integer> durations = getDurationsBySiteMac(orgId, financialSystemId, mainAccountCode);
        List<MainAccountType> mainAccountTypes = mainAccountTypeDao.findByDuration(durations);
        List<String> codes = new ArrayList<>();
        for (MainAccountType matc : mainAccountTypes) {
            codes.add(matc.code);
        }
        return codes;
    }

    public List<Integer> getDurationsBySiteMac(String orgId, String financialSystemId, String mainAccountCode) {
        List<Integer> durations = new ArrayList<>();
        List<MainAccountTemplate> templates =
                mainAccountTemplateDao.getMacTemplates(orgId, financialSystemId, mainAccountCode);

        for (MainAccountTemplate template : templates) {
            if (!durations.contains(template.duration)) {
                durations.add(template.duration);
            }
        }

        return durations;
    }

    List<String> getYears(List<Integer> yearsInt) {
        List<String> years = new ArrayList<>();
        Calendar cal = Calendar.getInstance();
        int year = cal.get(Calendar.YEAR);
        int month = cal.get(Calendar.MONTH);

        if (month >= 9) {
            year++;
        }

        for (Integer yearInt : yearsInt) {
            if (yearInt == 0 && !years.contains(String.valueOf(year))) {
                years.add(String.valueOf(year));
            }
            for (int i = 0; i < yearInt; i++) {
                if (!years.contains(String.valueOf(year - i))) {
                    years.add(String.valueOf(year - i));
                }
            }
        }

        return years;
    }

    public FinancialSystem getFinancialSystemById(String financialSystemId) {
        return financialSystemDao.findById(financialSystemId);
    }

    public List<String> getExistingProjectOrgs(String parentNodeId) {
        FundingNode parent = fundingNodeDao.findById(parentNodeId);
        List<String> parentOrgs = new ArrayList<>();
        for (FundingNodeChild child : parent.children) {
            for (AuthorizedOrg orgNode : child.authorizedOrgs) {
                if (orgNode.nodeRef != null) {
                    parentOrgs.add(orgNode.nodeRef.id);
                }
            }
        }
        return parentOrgs;
    }

    public ProcessingBalance getNewParentNode(String fundingSourceId) {
        FundingSource fundingSource = fundingSourceDao.findById(fundingSourceId);
        FundingSourceRef fsRef = fundingSource.getRef();

        FundingNode node = new FundingNode();
        node.status = EFundingStatus.ACTIVE;
        node.balances = new Balances();
        node.fundingSourceRefs = new ArrayList<>();
        node.fundingSourceRefs.add(fsRef);
        node.fundingNodeType = EFundingNodeType.PROJECT.toString();
        node.fiscalYear = financeCommonUtil.getCurrentFiscalYear();
        node.categories = new ArrayList<>();
        setNodeStatus(node);
        return processingBalanceFactory.getProcessingBalance(node);
    }

    public List<FunctionalArea> getFunctionalAreasByFinancialSystem(String financialSystemId) {
        FinancialSystem financialSystem = financialSystemDao.findById(financialSystemId);
        return functionalAreaDao.findByFinancialSystem(financialSystem.name);
    }

    void setNodeStatus(FundingNode node) {
        if (node != null) {
            if (node.retiredDate == null) {
                if (node.expiredDate == null) {
                    if (node.closedDate == null) {
                        node.status = EFundingStatus.ACTIVE;
                    } else {
                        node.status = EFundingStatus.CLOSED;
                    }
                } else {
                    node.status = EFundingStatus.EXPIRED;
                }
            } else {
                node.status = EFundingStatus.RETIRED;
            }
            if (node.children != null) {
                for (FundingNodeChild child : node.children) {
                    setNodeStatus(child);
                }
            }
        }
    }

    void setNodeStatus(FundingNodeChild node) {
        if (node != null) {
            if (node.retiredDate == null) {
                if (node.expiredDate == null) {
                    if (node.closedDate == null) {
                        node.status = EFundingStatus.ACTIVE;
                    } else {
                        node.status = EFundingStatus.CLOSED;
                    }
                } else {
                    node.status = EFundingStatus.EXPIRED;
                }
            } else {
                node.status = EFundingStatus.RETIRED;
            }
            if (node.children != null) {
                for (FundingNodeChild child : node.children) {
                    setNodeStatus(child);
                }
            }
        }
    }

    public FunctionalArea getFunctionalArea(String accountingSystemName, String functionalAreaIn) {
        List<FunctionalArea> functionalAreas =
                functionalAreaDao.findByFinancialSystemFunctionalArea(accountingSystemName, functionalAreaIn);

        FunctionalArea fa = null;
        if (functionalAreas.size() == 1) {
            fa = functionalAreas.get(0);
        }
        return fa;
    }

    public BudgetLineItem getBudgetLineItemByCode(String code) {
        return budgetLineItemDao.findByCodeIgnoreCase(code);
    }

    public BudgetLineItem getBudgetLineItemById(String budgetLineItemId) {
        return budgetLineItemDao.findById(budgetLineItemId);
    }

    public List<FundingNodeDTO> getMemorandumFunds(String organizationNodeId) {
        List<FundingNode> memorandumCenters = fundingNodeDao.getFundingNodesWithMemorandumSource(organizationNodeId);
        List <FundingNodeDTO> nodeList = new ArrayList<>();
        if (CollectionUtils.isNotEmpty(memorandumCenters)) {
            FundingNodeDTO fundingNodeDTO;
            for (FundingNode memorandumCenter : memorandumCenters) {
                fundingNodeDTO = new FundingNodeDTO();
                fundingNodeDTO.fundingNodeRef = memorandumCenter.getRef();
                if (CollectionUtils.isNotEmpty(memorandumCenter.children)) {
                    fundingNodeDTO.childRefs = new ArrayList<>();
                    for (FundingNodeChild child : memorandumCenter.children) {
                        fundingNodeDTO.childRefs.add(child.getRef());
                    }
                }
                nodeList.add(fundingNodeDTO);
            }
        }
        return nodeList;
    }

    public Configuration getConfigurationValue(String configurationName) {
        return configurationDao.getConfigurationByName(configurationName);
    }

    public MainAccountTemplate getMainAccountCodeTemplate(String code,
                                                      String financialSystem,
                                                      String fundCode,
                                                      String subAllocationHolder) {
        return mainAccountTemplateDao.getMainAccountCodeTemplate(
                code, financialSystem, fundCode, subAllocationHolder);
    }

    public List<FundingNodeBalance> getBalancesByChildId(List<String> fundingNodeChildIds) {

        List<FundingNode> topNodes = fundingNodeDao.getFundingNodes(fundingNodeChildIds);

        List<FundingNodeBalance> fundingNodeBalances = new ArrayList<>();
        for (FundingNode topNode: topNodes) {
            for (FundingNodeChild child: topNode.children) {
                if (fundingNodeChildIds.contains(child.id)) {
                    FundingNodeBalance balance = new FundingNodeBalance();
                    fundingNodeBalances.add(balance);
                    balance.ref = child.getRef();
                    balance.balances = child.balances;
                }
            }
        }

        return fundingNodeBalances;
    }

    @Override
    public void processDataReferenceUpdate(DataReferenceUpdate dataReferenceUpdate) {
        switch (dataReferenceUpdate.getRefObjectName()) {
            case "OrderInformationRef":
                OrderInformationRef orderInformationRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrderInformationRef.class);
                if (!dataReferenceUpdate.getEntityDeleted()) {
                    purchaseCardRegisterManager.updateOrderInformationRef(orderInformationRef);
                }
                break;
            case "OrganizationRef":
                OrganizationRef organizatinRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), OrganizationRef.class);
                if (!dataReferenceUpdate.getEntityDeleted()) {
                    updateOrganizationRefs(organizatinRef);
                }
                break;
            case "FundingSourceRef":
                FundingSourceRef fundingSourceRef = jsonUtil.tryDeserialize(dataReferenceUpdate.getObject(), FundingSourceRef.class);
                if (!dataReferenceUpdate.getEntityDeleted()) {
                    fundingNodeManager.updateFundingSourceRefs(fundingSourceRef);
                }
                break;
            default: break;
        }
    }

    void updateOrganizationRefs(OrganizationRef organizationRef) {
        financeReferenceDataManager.updateOrganizationRefs(organizationRef);

        fundingNodeDao.updateOrganizationRefs(organizationRef);
        updateAuthorizedOrgsOrganizationRef(organizationRef);

        fundingSourceDao.updateOrganizationRefs(organizationRef);
        fundingSequencesDao.updateOrganizationRefs(organizationRef);

        obligationDao.updateBuyerManagedByNodeRef(organizationRef);
        obligationDao.updateBuyerCurrentNodeRef(organizationRef);
        obligationDao.updateFundingNodeRefFundingSourceRefOwningOrg(organizationRef);
        obligationDao.updateFundingSourceRefOwningOrg(organizationRef);
    }

    private void updateAuthorizedOrgsOrganizationRef(OrganizationRef organizationRef) {
        String orgId = organizationRef.id;
        List<FundingNode> list = fundingNodeDao.findByAuthorizedOrgOrganizationRef(orgId);

        for (FundingNode fundingNode: list) {
            for (FundingNodeChild child: fundingNode.children) {
                if (child.authorizedOrgs != null) {
                    for (AuthorizedOrg authorizedOrg : child.authorizedOrgs) {
                        if (authorizedOrg.nodeRef.id.equals(orgId)) {
                            authorizedOrg.nodeRef = organizationRef;
                        }
                    }
                }
            }
            fundingNodeDao.update(fundingNode);
        }
    }

}
