package logicole.servers.finance.business;

import logicole.common.crossservice.util.PersistedEntityUtil;
import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.assemblage.AssemblageFinanceData;
import logicole.common.datamodels.finance.AuthorizedOrg;
import logicole.common.datamodels.finance.EFundingNodeType;
import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.FinanceBusinessEvent;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.FundingNodeConfigChild;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceFieldName;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceRef;
import logicole.common.datamodels.finance.fundingsource.FundingSourceWrapper;
import logicole.common.datamodels.finance.output.AuthorizedNode;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.finance.validation.FinanceValidationResponse;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.FundingNodeValidationException;
import logicole.common.general.util.CdiUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.finance.business.balance.ProcessingBalanceFactory;
import logicole.servers.finance.business.utils.DocumentIdUtil;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import logicole.servers.finance.business.utils.FundingNodeUtils;
import logicole.servers.finance.business.utils.FundingSourceUtils;
import logicole.servers.finance.business.validation.fundingnode.FundingChildCategoryTargetValidator;
import logicole.servers.finance.business.validation.fundingnode.IFundingNodeValidator;
import logicole.servers.finance.dao.FundingNodeConfigDao;
import logicole.servers.finance.dao.FundingNodeDao;
import logicole.servers.finance.dao.FundingSourceDao;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@ApplicationScoped
public class FundingNodeManager extends BaseManager {
    @Inject
    private FundingNodeDao fundingNodeDao;
    @Inject
    private FundingNodeConfigDao fundingNodeConfigDao;
    @Inject
    private FundingSourceDao fundingSourceDao;
    @Inject
    private ProcessingBalanceFactory processingBalanceFactory;
    @Inject
    private FinanceCommonUtil financeCommonUtil;
    @Inject
    private BusinessEventProcessor businessEventProcessor;
    @Inject
    private PersistedEntityUtil persistedEntityUtil;
    @Inject
    private CdiUtil cdiUtil;
    @Inject
    private FundingSourceUtils fundingSourceUtils;
    @Inject
    private FundingChildCategoryTargetValidator fundingChildCategoryTargetValidator;
    @Inject
    private FinanceValidationManager financeValidationManager;
    @Inject
    private DocumentIdUtil documentIdUtil;
    @Inject
    private FundingNodeUtils fundingNodeUtils;


    @PostConstruct
    public void postConstruct() {
        setDatabaseProperties("finance");
        this.baseMongoDao = fundingNodeDao;
    }

    public FundingParentChild getFundingNodes(String id) {

        FundingNode topNode = fundingNodeDao.getFundingNodes(id);
        if (topNode == null) {
            throw new ApplicationException("Invalid fund information");
        }
        FundingParentChild fpc = getNodes(id, topNode);
        setNodeStatus(fpc.parent);
        return fpc;
    }

    private FundingParentChild getNodes(String id, FundingNode parentNode) {
        FundingParentChild fpc = null;

        for (FundingNodeChild child : parentNode.children) {
            if (child.id.equalsIgnoreCase(id)) {
                fpc = new FundingParentChild();
                fpc.parent = parentNode;
                fpc.child = child;
                break;
            }
        }
        return fpc;
    }

    public List<FundingNode> getFundingNodesWithFundingSourceId(String id) {
        List<FundingNode> nodes = fundingNodeDao.getFundingNodesWithFundingSourceId(id);
        setNodeIsEditable(nodes);
        setNodeStatus(nodes);
        return nodes;
    }

    void setNodeIsEditable(List<? extends FundingNode> nodes) {
        for (FundingNode node : nodes) {
            if (EFundingStatus.ACTIVE == node.status) {
                node.isEditable = true;
            }
        }
    }

    public ProcessingBalance getFundingNodeById(String id) {
        FundingNode node = fundingNodeDao.getFundingNodeById(id);
        ProcessingBalance pb = null;
        if (node != null) {
            if (node.getId().equals(id)) {
                setNodeStatus(node);
                pb = processingBalanceFactory.getProcessingBalance(node);
            } else {
                FundingNodeChild retVal = getChildFromParent(id, node);
                setNodeStatus(retVal);
                pb = processingBalanceFactory.getProcessingBalance(retVal);
            }
        }
        return pb;
    }

    public List<ProcessingBalance> getFundingNodeChildren(String id) {
        List<FundingNodeChild> nodes = fundingNodeDao.getFundingNodeChildren(id);
        for (FundingNodeChild node : nodes) {
            setNodeStatus(node);
        }
        return getChildProcessingBalances(nodes);
    }

    public ProcessingBalance getParentProcessingBalance(String childId) {
        FundingNode node = fundingNodeDao.getFundingNodeById(childId);
        setNodeStatus(node);
        return processingBalanceFactory.getProcessingBalance(node);
    }

    public List<FundingNodeConfig> getAllowCreateFundingNodeConfigs(String financialSystem) {
        return fundingNodeConfigDao.getAllowCreateConfigsByFinancialSystem(financialSystem);
    }

    FundingNodeConfig getFundingNodeConfigByType(FundingSourceRef ref) {
        EFundingSourceType type = ref.type;
        EFundingSourceSubType subType = ref.subType;
        return getFundingNodeConfigByType(ref.financialSystemRef.id, type, subType);
    }

    public FundingNodeConfig getFundingNodeConfigByType(String financialSystemId, EFundingSourceType type, EFundingSourceSubType subType) {
        return fundingNodeConfigDao.getFundingNodeConfigByType(financialSystemId, type, subType);
    }

    public List<String> getSubTypesByFinancialSystems(List<String> financialSystems) {
        return fundingNodeConfigDao.getSubTypesByFinancialSystems(financialSystems);
    }

    public ProcessingBalance createOrUpdateFundingNode(FundingNode node, FundingSourceWrapper wrapper) {
        return createOrUpdateFundingNode(node, wrapper, true);
    }

    public ProcessingBalance createOrUpdateFundingNode(FundingNode node, FundingSourceWrapper wrapper, boolean useWrapper) {

        FundingNode updatedNode;
        if (node.getId() == null) {
            updatedNode = createFundingNode(node, wrapper, useWrapper);
        } else {
            updatedNode = updateFundingNode(node, wrapper, useWrapper, node.target);
        }

        setNodeStatus(updatedNode);
        return processingBalanceFactory.getProcessingBalance(updatedNode);
    }

    public FundingNode updateFundingNode(FundingNode node, FundingSourceWrapper wrapper, boolean useWrapper, MonetaryValue newTarget) {
        if (node == null) {
            throw new ApplicationException("Existing funding node not found for update");
        }
        MonetaryValue currentTarget = new MonetaryValue(node.target.getBigDecimalVal());

        FundingNode updated = safeUpdate(node, fundingNode -> {
            node.target = newTarget;

            checkDeletedCategories(node.categories, node.categories);

            checkChildTargets(node, wrapper);
            checkChildDeletedCategories(node.children, node.children);

            FinanceValidationResponse financeValidationResponse = validateTargets(node);
            if (financeValidationResponse.isResetChildTargets) {
                resetAllChildTargets(node);
            }
            processingBalanceFactory.calculateAvailableBalanceRecursive(node);
            logger.info(String.format("FundingNode target - current: %s, new: %s, name: %s", currentTarget, newTarget, node.name));
            return node;
        });
        String documentId = documentIdUtil.getDocumentId(updated);
        checkForUpdatedTarget(currentTarget, newTarget, updated, null, documentId);
        return updated;
    }

    private FundingNode createFundingNode(FundingNode node, FundingSourceWrapper wrapper, boolean useWrapper) {

        FundingSource fundingSource = null;
        if (useWrapper) {
            fundingSource = wrapper.fundingSource;
        } else {
            int i = 0;
            if (ListUtil.isEmpty(node.fundingSourceRefs)) {
                throw new ApplicationException(String.format("Funding Node - %s does not have a related Funding Source", node.name));
            }

            String id = node.fundingSourceRefs.get(0).id;
            while (fundingSource == null && i < 5) {
                fundingSource = fundingSourceDao.findById(id);
                i++;
            }
            if (fundingSource == null) {
                throw new ApplicationException("There was an issue retrieving the Funding Source from the database.");
            }
        }
        node.fundingSourceRefs = new ArrayList<>();
        node.fundingSourceRefs.add(fundingSource.getRef()); // unsure what PT is passing besides the id so making sure it is complete
        node.closedDate = fundingSource.closedDate;
        node.expiredDate = fundingSource.expiredDate;

        if (node.name == null) {
            if (fundingSource.sloa.projectIdentifier == null) {
                node.name = (new ObjectId()).toHexString().substring(0, 4);
            } else {
                node.name = fundingSource.sloa.projectIdentifier;
            }
        }
        node.setStatus();
        validateTargets(node);
        return fundingNodeDao.insert(node);
    }

    void resetAllChildTargets(FundingNode fndo) {
        for (FundingNodeChild child : fndo.children) {
            child.target = MonetaryValue.ZERO;
            for (FundingCategory cat : child.categories) {
                cat.target = MonetaryValue.ZERO;
            }
        }
    }

    public FinanceValidationResponse validateTargets(FundingNode fndo) {
        FinanceValidationResponse financeValidationResponse = financeValidationManager.validateAllFundingNodeTargets(fndo);
        List<String> errors = financeValidationResponse.errors;
        if (errors != null && !errors.isEmpty()) {
            throw new ApplicationException(String.join(", ", errors));
        }
        return financeValidationResponse;
    }

    void checkChildDeletedCategories(List<FundingNodeChild> persistedChildren, List<FundingNodeChild> updatedChildren) {
        for (FundingNodeChild persisted : persistedChildren) {
            Optional<FundingNodeChild> updatedFound = updatedChildren.stream().filter(updated -> updated.id.equals(persisted.id)).findFirst();
            if (updatedFound.isPresent()) {
                checkDeletedCategories(persisted.categories, updatedFound.get().categories);
            }
        }
    }

    void checkDeletedCategories(List<FundingCategory> persistedCategories, List<FundingCategory> updatedCategories) {
        for (FundingCategory persisted : persistedCategories) {
            boolean found = updatedCategories.stream().anyMatch(updated -> updated.commodityCodeRef.id.equals(persisted.commodityCodeRef.id));
            if (!found && persisted.balances.hasBalances()) {
                throw new ApplicationException("Cannot delete a Funding Category with non-zero balances");
            }
        }
    }

    public void verifyFundedTargetData(FundingSource fundingSource, FundingNode fundedProjectCenter) {
        if (fundingSource.target.compareTo(fundedProjectCenter.target) < 0) {
            MonetaryValue totalFundUtilization = fundedProjectCenter.balances.obligations.add(fundedProjectCenter.balances.commitments);
            if (fundingSource.target.compareTo(totalFundUtilization) < 0) {
                throw new ApplicationException("Project center utilization is higher than the new target");
            }
        }
        fundedProjectCenter.target = fundingSource.target;
        // Reset expense center targets as applicable
        checkChildTargets(fundedProjectCenter, null);
    }

    void checkForUpdatedTarget(MonetaryValue currentTarget, MonetaryValue newTarget,
                               FundingNode projectCenter, FundingNodeChild expenseCenter, String documentId) {
        if (!currentTarget.equals(newTarget)) {
            businessEventProcessor.handleEvent(this, businessEvent -> {
                if (projectCenter == null && expenseCenter == null) {
                    throw new ApplicationException("Invalid call to handle business event. Must have project or expense center");
                }
                businessEvent.microservice = EMicroservice.Finance;
                businessEvent.businessEventType = EBusinessEventType.ADJUST_FUND_TARGET;
                businessEvent.documentId = documentId;
                FinanceBusinessEvent financeBusinessEvent = new FinanceBusinessEvent();
                financeBusinessEvent.total = newTarget.subtract(currentTarget);
                financeBusinessEvent.beforeTarget = currentTarget;
                financeBusinessEvent.afterTarget = newTarget;
                if (projectCenter != null) {
                    businessEvent.fiscalYear = projectCenter.fiscalYear;
                    if (!ListUtil.isEmpty(projectCenter.fundingSourceRefs)) {
                        financeBusinessEvent.fundCode = projectCenter.fundingSourceRefs.get(0).sloa.fundCode;
                        businessEvent.managedByNodeRef = projectCenter.fundingSourceRefs.get(0).owningOrg;
                    }

                    financeBusinessEvent.projectCenterRef = projectCenter.getRef();
                }
                if (expenseCenter != null) {
                    financeBusinessEvent.fundCode = expenseCenter.fundingSourceRef.sloa.fundCode;
                    businessEvent.managedByNodeRef = expenseCenter.fundingSourceRef.owningOrg;
                    financeBusinessEvent.expenseCenterRef = expenseCenter.getRef();
                }
                businessEvent.financeBusinessEvent = financeBusinessEvent;
                return null;
            });
        }
    }

    void checkChildTargets(FundingNode node, FundingSourceWrapper wrapper) {

        if (ListUtil.isEmpty(node.fundingSourceRefs)) {
            throw new ApplicationException(String.format("Funding Node - %s does not have a related Funding Source", node.name));
        }
        FundingNodeConfig config = getFundingNodeConfigByType(node.fundingSourceRefs.get(0));
        FundingNodeConfigChild childConfig = config.children.get(0);

        if (wrapper != null && !ListUtil.isEmpty(wrapper.relatedExpenseCenters)) {
            for (FundingNodeChild fundingNodeChild : node.children) {
                fundingNodeChild.target = getTargetByName(fundingNodeChild.name, wrapper.relatedExpenseCenters);
            }
        }

        if (ListUtil.isEmpty(node.fundingSourceRefs)) {
            throw new ApplicationException(String.format("Funding Node - %s does not have a related Funding Source", node.name));
        }

        if ((childConfig.canZeroTargets && !processingBalanceFactory.hasAvailableUsage(node))
                || isWbsResetChildTargets(node.fundingSourceRefs.get(0).subType, node)
        ) {
            for (FundingNodeChild childNode : node.children) {
                childNode.target = MonetaryValue.ZERO;
                for (FundingCategory cat : childNode.categories) {
                    cat.target = MonetaryValue.ZERO;
                }
            }
        }
    }

    void checkCategoryTargets(FundingNodeChild node) {

        FundingNodeConfig config = getFundingNodeConfigByType(node.fundingSourceRef);
        FundingNodeConfigChild childConfig = config.children.get(0);

        MonetaryValue categoryTargetTotal = new MonetaryValue();
        for (FundingCategory cat : node.categories) {
            categoryTargetTotal = categoryTargetTotal.add(cat.target);
        }

        if ((childConfig.canZeroTargets && !processingBalanceFactory.hasAvailableUsage(node))) {
            for (FundingNodeChild childNode : node.children) {
                childNode.target = MonetaryValue.ZERO;
                for (FundingCategory cat : childNode.categories) {
                    cat.target = MonetaryValue.ZERO;
                }
            }
        }
    }

    boolean isWbsResetChildTargets(EFundingSourceSubType subType, FundingNode node) {
        List<EFundingSourceSubType> wbsTypes = EFundingSourceSubType.getWbsTypes();
        if (!wbsTypes.contains(subType)) {
            return false;
        }

        MonetaryValue childTargetSum = getchildNodeTargetSum(node);
        return childTargetSum.compareTo(node.target) > 0;
    }

    private MonetaryValue getchildNodeTargetSum(FundingNode node) {
        MonetaryValue total = new MonetaryValue();
        for (FundingNodeChild child : node.children) {
            total = total.add(child.target);
        }
        return total;
    }

    public ProcessingBalance updateFundingNodeChild(String id, FundingNodeChild child) {
        child.validateActiveStatus();
        FundingNode parent = getParentFundingNode(id);

        if (parent == null) {
            throw new FatalProcessingException("Parent FundingNode not found - " + id);
        }

        List<String> messages = fundingChildCategoryTargetValidator.validate(child, parent.getId());

        if (!messages.isEmpty()) {
            throw new FundingNodeValidationException(String.join(", ", messages));
        }

        List<FundingNodeChild> children = parent.children;
        FundingNodeChild updatedChild = this.processUpdateFundingNodeChild(parent, child, children);

        setNodeStatus(updatedChild);
        return processingBalanceFactory.getProcessingBalance(updatedChild);
    }

    IFundingNodeValidator getValidator(String overrideName) {
        IFundingNodeValidator validator;
        if (overrideName == null) {
            validator = null;
            //TODO: use the default validator class here
        } else {
            validator = cdiUtil.getNamedClass(overrideName, IFundingNodeValidator.class);
        }
        return validator;
    }

    public ProcessingBalance createFundingNodeChild(String id, FundingNodeChild childNode, FundingSource fundingSource) {
        FundingNode parent = getParentFundingNode(id);
        return createFundingNodeChild(parent, childNode, fundingSource);
    }

    public ProcessingBalance createFundingNodeChild(FundingNode parent, FundingNodeChild childNode, FundingSource fundingSource) {
        if (parent == null) {
            throw new FatalProcessingException("Parent FundingNode not found");
        }

        if (ListUtil.isEmpty(parent.fundingSourceRefs)) {
            throw new ApplicationException(String.format("Funding Node - %s does not have a related Funding Source", parent.name));
        }

        if (fundingSource == null) {
            fundingSource = fundingSourceDao.findById(childNode.fundingSourceRef.id);
        }

        childNode.fiscalYear = parent.fiscalYear;
        childNode.closedDate = parent.closedDate;
        childNode.expiredDate = parent.expiredDate;
        childNode.fundingSourceRef = fundingSource.getRef();
        childNode.fundingSourceSubType = childNode.fundingSourceRef.subType.displayText;

        setUsage(childNode, parent);
        childNode.setStatus();
        FundingNode retval = addChildToFundingNode(parent, childNode, fundingSource);
        setNodeStatus(retval);
        return processingBalanceFactory.getProcessingBalance(retval);
    }

    private void setUsage(FundingNodeChild child, FundingNode parent) {
        FundingNodeConfig config = getFundingNodeConfigByType(parent.fundingSourceRefs.get(0));
        FundingNodeConfigChild childConfig = getConfigChild(EFundingNodeType.EXPENSE.name(), config);
        if (CollectionUtils.isNotEmpty(childConfig.defaultUsageTypes)) {
            child.usage.addAll(childConfig.defaultUsageTypes);
        }
    }

    FundingNodeChild processUpdateFundingNodeChild(FundingNode parent, FundingNodeChild nodeChild, List<FundingNodeChild> children) {

        if (children == null) {
            throw new FatalProcessingException("Child FundingNode not found - " + nodeChild.id);
        }

        FundingNodeChild foundChild = null;
        MonetaryValue currentTarget = null;

        for (FundingNodeChild child : children) {
            String childId = child.id;

            if (nodeChild.id.equals(childId)) {
                foundChild = child;
                currentTarget = foundChild.target;
            } else {
                if (nodeChild.isDefault) {
                    child.isDefault = false;
                }
            }
        }

        if (foundChild == null) {
            throw new FatalProcessingException("Child FundingNode not found - " + nodeChild.id);
        }

        // TODO: create defaultFundingNodeValidator
        FundingNodeConfig config = getFundingNodeConfigByType(foundChild.fundingSourceRef);

        IFundingNodeValidator validator = getValidator(config.fundingNodeValidationOverride);
        // There is a TODO in getValidator but defaulting to null causes an exception
        if (validator != null) {
            validator.validate(parent);
        }

        checkCategoryTargets(nodeChild);

        MonetaryValue newTarget = new MonetaryValue(nodeChild.target.getBigDecimalVal());
        foundChild.description = nodeChild.description;
        foundChild.target = nodeChild.target;
        foundChild.usage = nodeChild.usage;
        foundChild.isDefault = nodeChild.isDefault;
        foundChild.categories = nodeChild.categories;

        parent.children = children;

        validateTargets(parent);

        fundingNodeDao.update(parent);
        String documentId = documentIdUtil.getDocumentId(foundChild);
        checkForUpdatedTarget(currentTarget, newTarget, parent, foundChild, documentId);

        return foundChild;
    }

    FundingNode getParentFundingNode(String id) {
        FundingNode parent = fundingNodeDao.findById(id);
        if (parent == null) {
            throw new FatalProcessingException("Parent FundingNode not found");
        }
        return parent;
    }

    public FundingNode addChildToFundingNode(String parentId, FundingNodeChild nodeChild) {
        FundingNode parent = fundingNodeDao.findById(parentId);
        if (parent == null) {
            throw new FatalProcessingException("Funding Node not found - " + parentId);
        }
        FundingSource fundingSource = fundingSourceDao.findById(nodeChild.fundingSourceRef.id);
        return addChildToFundingNode(parent, nodeChild, fundingSource);
    }

    public FundingNode addChildToFundingNode(FundingNode parent, FundingNodeChild nodeChild, FundingSource fundingSource) {

        // TODO Assuming that parent has only one funding source.  Doesn't work for Funded Program!!
        if (parent.fundingSourceRefs == null) {
            throw new FatalProcessingException("Unable to get funding source reference from parent");
        }
        // source ref should already be set at this point, check for existence anyway
        if (nodeChild.fundingSourceRef == null) {
            nodeChild.fundingSourceRef = parent.fundingSourceRefs.get(0);
        }

        if (nodeChild.authorizedOrgs == null) {
            throw new FatalProcessingException("Must be assigned an Organization reference");
        }

        nodeChild.id = new ObjectId().toString();
        logger.info("get child name - parent id - " + parent.getId());
        if (nodeChild.name == null) {
            nodeChild.name = fundingNodeUtils.getChildName(
                    nodeChild, fundingSource, nodeChild.name, null);
        }

        List<FundingNodeChild> children = parent.children;
        if (children == null) {
            children = new ArrayList<>();
        }
        children.add(nodeChild);

        parent.children = children;
        validateTargets(parent);
        parent = fundingNodeDao.update(parent);

        return parent;
    }

    public FundingNodeConfigChild getConfigChild(String type, FundingNodeConfig nodeConfig) {
        FundingNodeConfigChild retVal = null;

        for (FundingNodeConfigChild child : nodeConfig.children) {
            if (child.type.equalsIgnoreCase(type)) {
                retVal = child;
                break;
            } else {
                for (FundingNodeConfigChild levelTwoChild : child.children) {
                    if (levelTwoChild.type.equalsIgnoreCase(type)) {
                        retVal = levelTwoChild;
                        break;
                    }
                }
            }
        }
        return retVal;
    }

    public List<ProcessingBalance> getFundingNodesByBuyer(String id) {
        List<FundingNode> authorizedOrgs = fundingNodeDao.getFundingNodesByBuyer(id);
        for (FundingNode node : authorizedOrgs) {
            setNodeStatus(node);
        }
        return getProcessingBalances(authorizedOrgs);
    }

    List<ProcessingBalance> getProcessingBalances(List<FundingNode> nodes) {
        List<ProcessingBalance> balances = new ArrayList<>();
        for (FundingNode node : nodes) {
            ProcessingBalance balance = processingBalanceFactory.getProcessingBalance(node);
            balances.add(balance);
        }
        return balances;
    }

    List<ProcessingBalance> getChildProcessingBalances(List<FundingNodeChild> nodes) {
        List<ProcessingBalance> balances = new ArrayList<>();
        for (FundingNodeChild node : nodes) {
            ProcessingBalance balance = processingBalanceFactory.getProcessingBalance(node);
            balances.add(balance);
        }
        return balances;
    }

    public FundingNode removeBuyerFromFund(String expenseId, String buyerId) {
        FundingNode parent = fundingNodeDao.getFundingNodes(expenseId);
        Object[] vals = getChildFromParentWithBuyerId(parent, buyerId);
        FundingNode child = (FundingNode) vals[0];
        OrganizationRef buyer = (OrganizationRef) vals[1];
        child.authorizedOrgs.remove(buyer);
        FundingNode updated = fundingNodeDao.update(parent);
        setNodeStatus(updated);
        return updated;
    }

    Object[] getChildFromParentWithBuyerId(FundingNode parent, String buyerId) {
        Object[] vals = null;
        for (FundingNodeChild child : parent.children) {
            for (AuthorizedOrg buyer : child.authorizedOrgs) {
                if (buyerId.equals(buyer.nodeRef.getId())) {
                    vals = new Object[2];
                    vals[0] = child;
                    vals[1] = buyer;
                    break;
                }
            }
            if (vals != null) {
                break;
            }
        }
        return vals;
    }

    public FundingNode updateBuyer(String expenseCenterId, AuthorizedOrg buyerIn) {
        FundingNode parent = fundingNodeDao.getFundingNodes(expenseCenterId);
        FundingNodeChild child = getChildFromParent(expenseCenterId, parent);
        updateBuyerRef(buyerIn, child);

        FundingNode updated = fundingNodeDao.update(parent);
        setNodeStatus(updated);
        return updated;
    }

    void updateBuyerRef(AuthorizedOrg buyerIn, FundingNodeChild child) {
        boolean foundBuyer = false;
        for (AuthorizedOrg authorizedOrg : child.authorizedOrgs) {
            if (buyerIn.nodeRef.getId().equals(authorizedOrg.nodeRef.getId())) {
                authorizedOrg.nodeRef.name = buyerIn.nodeRef.name;
                foundBuyer = true;
                break;
            }
        }
        if (!foundBuyer) {
            child.authorizedOrgs.add(buyerIn);
        }
    }

    FundingNodeChild getChildFromParent(String expenseCenterId, FundingNode parent) {
        FundingNodeChild found = null;

        for (FundingNodeChild child : parent.children) {
            if (child.id.equals(expenseCenterId)) {
                found = child;
                break;
            }
        }
        if (found == null) {
            throw new FatalProcessingException("Child node not found - " + expenseCenterId);
        }
        return found;
    }

    public List<String> getAllFundingNodeFiscalYears(List<String> nodeIds) {
        return fundingNodeDao.getFiscalYearsByOrgId(nodeIds);
    }

    public List<FundingNode> getAllFundingNodes(String fiscalYear) {
        String orgId = requestData.getCurrentUserRef().currentOrgId;
        List<FundingNode> fundingNodes = fundingNodeDao.findByFundingSourceFiscalYear(orgId, fiscalYear);
        for (FundingNode node : fundingNodes) {
            setNodeStatus(node);
        }

        // Flatten list for search screen
        List<FundingNode> retval = new ArrayList<>();
        for (FundingNode fundingNode : fundingNodes) {
            retval.addAll(unwindFundingNode(fundingNode));
        }
        return retval;
    }

    List<FundingNode> unwindFundingNode(FundingNode fundingNode) {
        List<FundingNode> retval = new ArrayList<>();

        if (fundingNode.children == null || fundingNode.children.isEmpty()) {
            retval.add(fundingNode);
        } else {
            for (FundingNodeChild child : fundingNode.children) {
                List<FundingNodeChild> childNodes = unwindFundingChild(child);
                for (FundingNodeChild childNode : childNodes) {
                    FundingNode newFundingNode = new FundingNode(fundingNode);
                    newFundingNode.fundingSourceRefs.clear();
                    newFundingNode.fundingSourceRefs.add(childNode.fundingSourceRef);
                    List<FundingNodeChild> newChildren = new ArrayList<>();
                    newChildren.add(childNode);
                    newFundingNode.children = newChildren;
                    retval.add(newFundingNode);
                }
            }
        }
        return retval;
    }

    List<FundingNodeChild> unwindFundingChild(FundingNodeChild fundingChild) {
        List<FundingNodeChild> retval = new ArrayList<>();

        if (fundingChild.children == null || fundingChild.children.isEmpty()) {
            retval.add(fundingChild);
        } else {
            for (FundingNodeChild child : fundingChild.children) {
                List<FundingNodeChild> childNodes = unwindFundingChild(child);
                for (FundingNodeChild childNode : childNodes) {
                    FundingNodeChild newFundingNodeChild = new FundingNodeChild(fundingChild);
                    newFundingNodeChild.fundingSourceRef = childNode.fundingSourceRef;
                    List<FundingNodeChild> newChildren = new ArrayList<>();
                    newChildren.add(childNode);
                    newFundingNodeChild.children = newChildren;
                    retval.add(newFundingNodeChild);
                }
            }
        }
        return retval;
    }

    public List<AuthorizedNode> getExpenseCenters(@NotNull String organizationNodeId, @NotNull String financialSystemId, @NotNull CommodityCodeRef commodityCodeRef) {
        List<FundingNode> fundingNodes = fundingNodeDao.getFundingNodesByBuyerAndCommodity(organizationNodeId, financialSystemId, commodityCodeRef);
        return getExpenseCenters(organizationNodeId, fundingNodes);
    }

    public List<AuthorizedNode> getExpenseCenters(@NotNull String organizationNodeId) {
        List<FundingNode> fundingNodes = fundingNodeDao.getFundingNodesByBuyer(organizationNodeId);
        return getExpenseCenters(organizationNodeId, fundingNodes);
    }

    private List<AuthorizedNode> getExpenseCenters(String organizationNodeId, List<FundingNode> fundingNodes) {
        List<AuthorizedNode> expenseCenters = new ArrayList<>();

        if (fundingNodes != null) {
            fundingNodes.forEach(node ->
                    node.children.forEach(child -> child.authorizedOrgs.forEach(buyer -> {
                        if (buyer != null && buyer.nodeRef != null &&
                                buyer.nodeRef.getId().equals(organizationNodeId)) {
                            AuthorizedNode expense = new AuthorizedNode();
                            expense.fundingNodeRef = child.getRef();
                            expense.processingBalance = processingBalanceFactory.getProcessingBalance(node);
                            expense.validFundingCategories = new ArrayList<>();
                            expenseCenters.add(expense);
                        }
                    })));
        }
        return expenseCenters;
    }

    public AuthorizedNode getDefaultExpenseCenter(@NotNull String organizationNodeId) {
        AuthorizedNode authorizedNode = new AuthorizedNode();
        List<? extends FundingNode> fundingNodes = fundingNodeDao.getDefaultFundingNode(organizationNodeId);

        if (!fundingNodes.isEmpty()) {
            FundingNode fNode = fundingNodes.get(0);
            FundingNodeChild expCenter = getOrgsExpenseCenterWithinProjectCenter(fNode, organizationNodeId);
            authorizedNode.fundingNodeRef = expCenter.getRef();
            authorizedNode.validFundingCategories = new ArrayList<>();

            authorizedNode.processingBalance = processingBalanceFactory.getProcessingBalance(expCenter);
        }

        return authorizedNode;
    }

    private FundingNodeChild getOrgsExpenseCenterWithinProjectCenter(FundingNode fNode, String organizationNodeId) {
        FundingNodeChild node = null;
        for (FundingNodeChild exp : fNode.children) {
            for (AuthorizedOrg org : exp.authorizedOrgs) {
                if (org.nodeRef.id.equalsIgnoreCase(organizationNodeId)) {
                    node = exp;
                    break;
                }
            }
        }
        return node;
    }

    public FundingNode setDefaultFund(String orgId, String fundingChildId, String resetFlag) {
        List<FundingNode> fundingNodes = fundingNodeDao.findByAuthorizedOrgId(orgId);

        if (fundingNodes.isEmpty()) {
            throw new FatalProcessingException(String.format("Expense center %s not found", orgId));
        }
        FundingNode nodeWithDefault = null;
        for (FundingNode parent : fundingNodes) {
            boolean updated = false;
            for (FundingNodeChild child : parent.children) {
                if (child.status.equals("ACTIVE")) {
                    updated = setIsDefault(child, orgId, fundingChildId, resetFlag);
                }
            }
            if (updated) {
                nodeWithDefault = parent;
                fundingNodeDao.update(parent);
            }
        }

        setNodeStatus(nodeWithDefault);
        return nodeWithDefault;
    }

    public boolean setIsDefault(FundingNodeChild child, String orgId, String fundingChildId, String resetFlag) {
        boolean updated = false;
        for (AuthorizedOrg authorizedOrg : child.authorizedOrgs) {
            if (authorizedOrg.nodeRef.name.equals(orgId)) {
                if (child.id.equals(fundingChildId)) {
                    authorizedOrg.isDefault = "true".equals(resetFlag);
                } else {
                    authorizedOrg.isDefault = false;
                }
                updated = true;
            }
        }

        return updated;
    }

    public List<FundingNode> getNewFilteredChildFundingNodes(String parentNodeId, int size) {
        FundingNode parent = fundingNodeDao.findById(parentNodeId);
        List<FundingNode> list = new ArrayList<>();

        for (int i = 0; i < size; i++) {
            FundingNode node = new FundingNode();
            node.fundingNodeType = EFundingNodeType.EXPENSE.toString();
            node.fiscalYear = parent.fiscalYear;
            node.status = EFundingStatus.ACTIVE;

            node.fundingSourceRefs = parent.fundingSourceRefs;

            setNodeStatus(node);
            list.add(node);
        }

        return list;
    }

    public void updateFundStatusById(String fundSourceId, EFundingStatus status) {
        List<FundingNode> list = fundingNodeDao.getFundingNodesWithFundingSourceId(fundSourceId);

        for (FundingNode node : list) {
            updateParentChildStatus(node, fundSourceId, status);
        }
    }

    FundingNode updateParentChildStatus(FundingNode parent, String fundSourceId, EFundingStatus status) {

        FundingSourceRef fundingSourceRef = parent.fundingSourceRefs.get(0);
        boolean isFundedProgram = fundingSourceUtils.isFundedProgram(fundingSourceRef);
        long activeFundedProgramCount = 0;
        if (isFundedProgram) {
            activeFundedProgramCount = fundingSourceDao.getActiveFundedProgramCount(
                    parent.fundingSourceRefs.get(0).association,
                    getCurrentUser().currentOrgId);
        }
        boolean isLastActiveFundedProgram = isFundedProgram && activeFundedProgramCount == 0;

        boolean allowParentUpdate = StringUtils.isBlank(fundSourceId) || !isFundedProgram || isLastActiveFundedProgram;
        boolean hasChildren = !ListUtil.isEmpty(parent.children) && (parent.children.stream().anyMatch(child -> child.fundingSourceRef.id.equals(fundSourceId)));

        if (isFundedProgram) {
            parent = updateFundingNodeStatusFundedProgram(parent, fundSourceId, status, allowParentUpdate, hasChildren);
        } else {
            parent = fundingNodeDao.updateFundingNodeStatus(parent._id, status, hasChildren);
        }

        parent.setStatus();
        return parent;
    }

    FundingNode updateFundingNodeStatusFundedProgram(FundingNode parent, String fundSourceId, EFundingStatus status, boolean allowParentUpdate, boolean hasChildren) {
        Date now = new Date();
        if (allowParentUpdate) {
            if (EFundingStatus.EXPIRED == status) {
                parent.expiredDate = now;
            } else if (EFundingStatus.RETIRED == status) {
                parent.retiredDate = now;
            }
        }
        if (hasChildren) {
            for (FundingNodeChild child: parent.children) {
                if (child.fundingSourceRef.id.equals(fundSourceId)) {
                    if (EFundingStatus.EXPIRED == status) {
                        child.expiredDate = now;
                    } else if (EFundingStatus.RETIRED == status) {
                        child.retiredDate = now;
                    }
                }
            }
        }
        if (allowParentUpdate || hasChildren) {
            fundingNodeDao.update(parent);
        }
        return parent;
    }

    public ProcessingBalance retireFund(FundingNode node) {
        FundingNode parent = fundingNodeDao.getFundingNodeById(node.getId());
        FundingNode updatedNode;
        if (parent.getId().equals(node.getId())) {
            boolean hasChildren = !ListUtil.isEmpty(parent.children);
            fundingNodeDao.updateFundingNodeStatus(node._id, EFundingStatus.RETIRED, hasChildren);
            updatedNode = node;
        } else {
            FundingNodeChild childNode = getChildFromParent(node.getId(), parent);
            updatedNode = fundingNodeDao.updateFundingNodeChildStatus(node._id, childNode.id, EFundingStatus.RETIRED);
        }
        //setNodeStatus(updatedNode);
        return processingBalanceFactory.getProcessingBalance(updatedNode);
    }

    public ProcessingBalance unretireFund(FundingNode node) {
        FundingNode parent = fundingNodeDao.getFundingNodeById(node.getId());
        if (parent.getId().equals(node.getId())) {
            unretireParent(parent);
        } else {
            FundingNodeChild childNode = getChildFromParent(node.getId(), parent);
            unretireChild(parent, childNode);
        }
        parent = fundingNodeDao.update(parent);
        setNodeStatus(parent);
        return processingBalanceFactory.getProcessingBalance(parent);
    }

    void unretireParent(FundingNode parent) {
        FundingSourceRef fsRef = parent.fundingSourceRefs.get(0);
        FundingSource fundingSource = fundingSourceDao.findById(fsRef.id);
        if (fundingSource.retiredDate == null) {
            parent.retiredDate = null;
        }
    }

    void unretireChild(FundingNode parent, FundingNodeChild childNode) {
        if (parent.retiredDate == null) {
            childNode.retiredDate = null;
        }
    }

    void setNodeStatus(List<FundingNode> nodes) {
        for (FundingNode node : nodes) {
            node.setStatus();
            if (node.children != null) {
                for (FundingNodeChild child : node.children) {
                    setNodeStatus(child);
                }
            }
        }
    }

    void setNodeStatus(FundingNode node) {
        node.setStatus();
        setFundingSourceRefStatus(node);

        if (node.children != null) {
            for (FundingNodeChild child : node.children) {
                setNodeStatus(child);
            }
        }
    }

    private void setFundingSourceRefStatus(FundingNode node) {
        List<String> fundSourceIds = node.fundingSourceRefs.stream().map(fs -> fs.id).collect(Collectors.toList());
        List<FundingSource> sources = fundingSourceDao.findByIds(fundSourceIds);
        node.fundingSourceRefs.clear();
        for (FundingSource source : sources) {
            source.setStatus();
            node.fundingSourceRefs.add(source.getRef());
        }
    }

    void setNodeStatus(FundingNodeChild nodeChild) {
        if (nodeChild != null) {
            nodeChild.setStatus();
            if (nodeChild.children != null) {
                for (FundingNodeChild child : nodeChild.children) {
                    setNodeStatus(child);
                }
            }
        }
    }

    boolean isValidCategoryTargets(MonetaryValue target, List<FundingCategory> categories) {
        boolean retval = false;
        MonetaryValue categoryTargets = new MonetaryValue();
        for (FundingCategory cat: categories) {
            categoryTargets = categoryTargets.add(cat.target);
        }

        if (target.compareTo(categoryTargets) >= 0) {
            retval = true;
        }
        return retval;
    }

    public void autoGenerateParentNode(FundingSource fundingSource, FundingNodeConfig config, FundingSourceWrapper wrapper) {
        if (config == null || fundingSource == null) {
            throw new FatalProcessingException("FundingSource or FundingNodeConfig is empty.");
        }
        FundingNodeConfigChild childConfig = config.children.get(0);
        if (!childConfig.autoGenerate) {
            return;
        }

        FundingNode addNode = new FundingNode();
        OrganizationRef buyer = wrapper.buyer;

        addNode.name = fundingNodeUtils.getParentName(childConfig, fundingSource);
        addNode.description = fundingNodeUtils.getParentDesciption(childConfig, fundingSource);

        addNode.fiscalYear = financeCommonUtil.getCurrentFiscalYear();
        addNode.fundingNodeType = childConfig.type;
        addNode.fundingSourceRefs.add(fundingSource.getRef());
        addNode.target = fundingSource.target;

        ProcessingBalance processingBalance = createOrUpdateFundingNode(addNode, wrapper);

        autogenerateChildNode(config, processingBalance.fundingNode,
                wrapper.relatedExpenseCenters, fundingSource, buyer);
    }

    void autogenerateChildNode(FundingNodeConfig config,
                              FundingNode addNode, List<FundingNodeRef> relatedExpenseCenters,
                               FundingSource fundingSource, OrganizationRef buyer) {

        for (FundingNodeConfigChild grandChildConfig: config.children.get(0).children) {
            if (grandChildConfig.autoGenerate && buyer != null) {
                FundingNodeChild childNode = new FundingNodeChild();
                childNode.authorizedOrgs.add(new AuthorizedOrg(buyer, fundingSource.sloa.costCenter));
                if (config.includeExpenseCenterUpdate) {
                    childNode.target = getTargetByName(grandChildConfig.defaultNamePrefix, relatedExpenseCenters);
                }
                childNode.expiredDate = addNode.expiredDate;
                childNode.fiscalYear = addNode.fiscalYear;
                childNode.fundingSourceRef = fundingSource.getRef();
                childNode.closedDate = addNode.closedDate;
                childNode.fundingNodeType = grandChildConfig.type;
                childNode.name = fundingNodeUtils.getChildName(childNode, fundingSource, "", grandChildConfig);
                if (StringUtils.isNotBlank(grandChildConfig.defaultDescriptionFormat)) {
                    childNode.description = fundingNodeUtils.getFundingChildDescription(buyer, fundingSource, grandChildConfig);
                }
                else {
                    childNode.description = grandChildConfig.type;
                }
                childNode.fiscalYear = financeCommonUtil.getCurrentFiscalYear();

                createFundingNodeChild(addNode, childNode, fundingSource);
            }
        }
    }

    MonetaryValue getTargetByName(String defaultNamePrefix, List<FundingNodeRef> relatedExpenseCenters) {
        MonetaryValue retval = new MonetaryValue();
        if (relatedExpenseCenters != null) {
            for (FundingNodeRef ref : relatedExpenseCenters) {
                if (ref.name.startsWith(defaultNamePrefix)) {
                    retval = ref.target;
                    break;
                }
            }
        }
        return retval;
    }

    public boolean hasBeenUsed(String fundingSourceId) {
        boolean hasBeenUsed = false;
        List<FundingNode> fundingNodes = fundingNodeDao.getFundingNodesWithFundingSourceId(fundingSourceId);
        for (FundingNode fundingNode : fundingNodes) {
            if (fundingNode.balances.hasBalances()) {
                hasBeenUsed = true;
                break;
            }
        }

        return hasBeenUsed;
    }

    public List<FundingNodeConfig> getFundingNodeConfigByFinanceSystem(String financeSystemName) {
        return fundingNodeConfigDao.getFundingNodeConfigsByFinanceSystem(financeSystemName);
    }

    public List<String> getfundingSourceIds(String currentOrgId, String fiscalYear) {
        return fundingNodeDao.getfundingSourceIds(currentOrgId, fiscalYear);
    }

    public void cascadeTargetUpdate(FundingSourceWrapper wrapper, MonetaryValue newTarget) {
        List<FundingNode> fundingNodes = fundingNodeDao.getFundingNodesWithFundingSourceId(wrapper.fundingSource.getId());
        if (fundingNodes.isEmpty()) {
            return;
        }
        if (fundingNodes.size() > 1) {
            throw new ApplicationException("More than one Funding Node found for a Funding Source");
        }
        FundingNode node = fundingNodes.get(0);
        updateFundingNode(node, wrapper, true, newTarget);
    }

    public List<FundingNode> getFundingNodesByOrgId(String orgId) {
        return fundingNodeDao.findProjectCentersByOrgId(orgId);
    }

    public List<FundingNode> getFundingNodesByOrgAndCostCenter(String orgId, String cosCenter) {
        List<FundingSource> fundingSources = fundingSourceDao.getActiveFundingSourcesByOrgId(orgId);

        List<FundingSource> filteredFundingSources = fundingSources.stream().filter(source -> {
           String responsibleCostCenter = source.getFinancialSystemFieldValue(EFundingSourceFieldName.RESPONSIBLE_COST_CENTER);
           return (source.sloa.costCenter != null && source.sloa.costCenter.equals(responsibleCostCenter));
        }).collect(Collectors.toList());

        List<String> fundingSourceIds = persistedEntityUtil.getIds(filteredFundingSources);
        List<FundingNode> nodes = fundingNodeDao.getFundingNodesByOrgAndCostCenter(orgId, cosCenter, fundingSourceIds);
        for (FundingNode node : nodes) {
            setNodeStatus(node);
        }

        return nodes;
    }

    public FundingNode getFundingNodeOnly(String id) {
        return fundingNodeDao.findById(id);
    }

    public boolean targetUpdateAllowed(String fundingSourceId, MonetaryValue newTarget) {
        MonetaryValue totalFundUtilization = new MonetaryValue();

        List<FundingNode> fundingNodes = getFundingNodesWithFundingSourceId(fundingSourceId);
        for (FundingNode node : fundingNodes) {
            totalFundUtilization = totalFundUtilization.add(node.balances.obligations.add(node.balances.commitments));
        }

        return newTarget.compareTo(totalFundUtilization) >= 0;
    }

    List<FundingNodeRef> getNewExpenseCenters(List<FundingNodeConfigChild> childConfigs) {
        List<FundingNodeRef> refs = new ArrayList<>();
        for (FundingNodeConfigChild child: childConfigs) {
            FundingNodeRef ref = new FundingNodeRef();
            ref.name = child.defaultNamePrefix;
            ref.target = new MonetaryValue();
            refs.add(ref);
        }
        return refs;
    }

    public List<AssemblageFinanceData> getAssemblageFinanceData(String organizationId, boolean isLog) {
        List<FundingNode> fundingNodes = fundingNodeDao.getAssemblageDataByOrganization(organizationId, isLog);

        List<AssemblageFinanceData> dtos = new ArrayList<>();
        for (FundingNode node: fundingNodes) {
           FundingSourceRef fundingSourceRef = node.fundingSourceRefs.get(0);
            FundingSource fundingSource = fundingSourceDao.findById(fundingSourceRef.id);

            AssemblageFinanceData dto = new AssemblageFinanceData();
            dto.fiscalYear = node.fiscalYear;
            dto.projectCenter = node.name;
            dto.organizationRef = node.fundingSourceRefs.get(0).owningOrg;
            dto.fundNumber = fundingSource.getFinancialSystemField(EFundingSourceFieldName.FUND_NUMBER.displayText);
            dto.fundSource = fundingSource.getFinancialSystemField(EFundingSourceFieldName.FUND_SOURCE.displayText);
            dto.fundType = fundingSource.getFinancialSystemField(EFundingSourceFieldName.FUND_DESCRIPTION.displayText);
            getActiveAssemblageExpenseCenters(organizationId, dto, node.children);
            if (dto.direct != null || dto.sales != null || !dto.expenseCenters.isEmpty()) {
                dtos.add(dto);
            }
        }
        return dtos;
    }

    private void getActiveAssemblageExpenseCenters(String organizationId, AssemblageFinanceData dto, List<FundingNodeChild> children) {

        children.forEach(child -> {
            child.setStatus();
            if (child.usage != null && child.usage.contains("Assemblage") && EFundingStatus.ACTIVE == child.status) {
                if (child.name.startsWith("Direct")) {
                    dto.direct = child.getRef();
                } else if (child.name.startsWith("Sales")) {
                    dto.sales = child.getRef();
                } else {
                    // double check child auth org in case project center has expense centers for multiple customers
                    boolean containsOrg = child.authorizedOrgs.stream().anyMatch(org -> StringUtils.equals(org.nodeRef.id, organizationId));
                    if (containsOrg) {
                        dto.expenseCenters.add(child.getRef());
                    }
                }
            }
        });

    }

    public void updateFundingSourceRefs(FundingSourceRef fundingSourceRef) {
        fundingNodeDao.updateFundingSourceRefs(fundingSourceRef);
        updateChildFundingSourceRef(fundingSourceRef);
    }


    private void updateChildFundingSourceRef(FundingSourceRef fundingSourceRef) {
        String fundingSourceId = fundingSourceRef.id;
        List<FundingNode> list = fundingNodeDao.findByFundingSource(Arrays.asList(fundingSourceId));

        for (FundingNode fundingNode: list) {
            List<String> childIds = new ArrayList<>();
            for (FundingNodeChild child: fundingNode.children) {
                if (child.fundingSourceRef.id != null && child.fundingSourceRef.id.equals(fundingSourceId)) {
                    childIds.add(child.id);
                }
            }
            if (!ListUtil.isEmpty(childIds)) {
                fundingNodeDao.updateChildFundingSourceRefs(fundingNode._id, childIds, fundingSourceRef);
            }
        }
    }

    public FundingNode safeUpdate(FundingNode fundingNode, Function<FundingNode, FundingNode> someFunction) {
        FundingNode result = someFunction.apply(fundingNode);
        long updateCount = fundingNodeDao.safeUpdate(result);

        if (updateCount != 1) {
                throw new ApplicationException("Fund updated by another user. Please try again.");
        }
        return result;
    }

}
