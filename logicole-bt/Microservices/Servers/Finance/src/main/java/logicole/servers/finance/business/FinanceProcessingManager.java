package logicole.servers.finance.business;


import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.businessevent.BusinessEventHistory;
import logicole.common.datamodels.finance.BalancesDifferences;
import logicole.common.datamodels.finance.FinanceBusinessEvent;
import logicole.common.datamodels.finance.FinanceDecision;
import logicole.common.datamodels.finance.referencedata.FundingCategory;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeChild;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.FundingParentChild;
import logicole.common.datamodels.finance.ProcessingBalance;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.output.Commitment;
import logicole.common.datamodels.finance.output.Credit;
import logicole.common.datamodels.finance.output.Expense;
import logicole.common.datamodels.finance.output.FinanceOutput;
import logicole.common.datamodels.finance.output.NSale;
import logicole.common.datamodels.finance.output.Obligation;
import logicole.common.datamodels.finance.output.RSale;
import logicole.common.datamodels.finance.output.TransientProcessingHistory;
import logicole.common.datamodels.finance.output.request.OutputDataRequest;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.finance.request.FinanceItem;
import logicole.common.datamodels.finance.request.FmFinanceItem;
import logicole.common.datamodels.finance.request.RequestGroup;
import logicole.common.datamodels.finance.request.RequestGroupProcessing;
import logicole.common.datamodels.finance.response.Balances;
import logicole.common.datamodels.finance.response.CommonFinanceResponse;
import logicole.common.datamodels.finance.response.ResponseGroup;
import logicole.common.datamodels.finance.response.ResponseItem;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FinanceUpdateException;
import logicole.common.general.util.CdiUtil;
import logicole.common.general.util.ListUtil;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.business.FinanceRequestData;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.finance.business.balance.ProcessingBalanceFactory;
import logicole.servers.finance.business.processor.IFinanceProcessor;
import logicole.servers.finance.business.utils.FundingNodeUtils;
import logicole.servers.finance.dao.FinanceDecisionDao;
import logicole.servers.finance.dao.FundingNodeDao;
import logicole.servers.finance.dao.FundingSourceDao;
import logicole.servers.finance.dao.OutputDataRequestDao;
import logicole.servers.finance.dao.outputdata.CommitmentDao;
import logicole.servers.finance.dao.outputdata.CreditDao;
import logicole.servers.finance.dao.outputdata.ExpenseDao;
import logicole.servers.finance.dao.outputdata.NSaleDao;
import logicole.servers.finance.dao.outputdata.ObligationDao;
import logicole.servers.finance.dao.outputdata.RSaleDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class FinanceProcessingManager extends BaseManager {

    @Inject
    private FinanceDecisionDao financeDecisionDao;
    @Inject
    private CdiUtil cdiUtil;
    @Inject
    private DecisionManager decisionManager;
    @Inject
    private FundingNodeDao fundingNodeDao;
    @Inject
    private ProcessingBalanceFactory processingBalanceFactory;
    @Inject
    private FundingNodeManager fundingNodeManager;
    @Inject
    private BusinessEventProcessor businessEventProcessor;
    @Inject
    private OutputDataRequestDao outputDataRequestDao;
    @Inject
    FundingSourceDao fundingSourceDao;
    @Inject
    private CommitmentDao commitmentDao;
    @Inject
    private CreditDao creditDao;
    @Inject
    private ExpenseDao expenseDao;
    @Inject
    private NSaleDao nSaleDao;
    @Inject
    private ObligationDao obligationDao;
    @Inject
    private RSaleDao rSaleDao;
    @Inject
    private PurchaseCardRegisterManager purchaseCardRegisterManager;
    @Inject
    FundingNodeUtils fundingNodeUtils;

    @PostConstruct
    public void postConstruct() {
        setDatabaseProperties("finance");
    }

    public CommonFinanceResponse processRequestGroup(RequestGroupProcessing requestGroupProcessing) {
        RequestGroup requestGroup = requestGroupProcessing.requestGroup;

        EBusinessEventType eventType = requestGroupProcessing.eventType;
        String sourceType = requestGroupProcessing.sourceType;
        CommonFinanceResponse commonFinanceResponse = requestGroupProcessing.commonFinanceResponse;

        ResponseGroup responseGroup = new ResponseGroup();
        responseGroup.fundingNodeRef = requestGroup.fundingNodeRef;
        responseGroup.currentNodeRef = requestGroup.currentNodeRef;
        responseGroup.eventType = eventType;
        FundingParentChild fpc = fundingNodeManager.getFundingNodes(requestGroup.fundingNodeRef.id);
        FundingNode parentNode = fpc.parent;
        FundingNodeChild childNode = fpc.child;

        BalancesDifferences diff = new BalancesDifferences();

        for (FinanceItem item : requestGroup.items) {
            try {
                processFinanceItem(requestGroup, item, fpc, eventType, sourceType, responseGroup, diff);
                responseGroup.addErrors(item);
            } catch (ApplicationException ex) {
                responseGroup.addError(item, ex.getMessage());
            }
        }
        if (responseGroup.errorCount > 0 && requestGroup.throwExceptionOnError) {
            throw new ApplicationException(responseGroup.getUniqueErrors());
        }

        applyBalanceChanges(parentNode, childNode, diff);

        try {
            validateAvailableBalance(childNode, parentNode, diff);
        } catch (FinanceUpdateException financeUpdateException) {
            if (!(requestGroup.overrideFundsAvailabilityCheck &&
                    EFundingSourceSubType.MEMORANDUM.equals(childNode.fundingSourceRef.subType))) {
                throw financeUpdateException;
            }
        }

        if (diff.hasDifferences()) {
            callUpdate(parentNode, childNode, diff, requestGroup.overrideFundsAvailabilityCheck);
        }

        writeHistory(responseGroup);

        ProcessingBalance parentProcessingBalance =
                processingBalanceFactory.getProcessingBalance(fpc.parent);
        responseGroup.endingBalances.add(parentProcessingBalance);

        ProcessingBalance childProcessingBalance =
                processingBalanceFactory.getProcessingBalance(fpc.child);
        responseGroup.endingBalances.add(childProcessingBalance);

        commonFinanceResponse.responseGroups.add(responseGroup);
        persistOutput(commonFinanceResponse.responseGroups);

        if (requestGroup.purchaseCardRef != null) {
            purchaseCardRegisterManager.persistRegister(requestGroupProcessing);
        }
        return commonFinanceResponse;
    }

    void applyBalanceChanges(FundingNode parentNode, FundingNodeChild childNode, BalancesDifferences diff) {
        fundingNodeUtils.applyBalanceChanges(parentNode.balances, diff.parentDiff);
        fundingNodeUtils.applyBalanceChanges(childNode.balances, diff.childDiff);
        parentNode.categories = fundingNodeUtils.applyCommodityBalanceChanges(parentNode.categories, diff.parentCategories);
        childNode.categories = fundingNodeUtils.applyCommodityBalanceChanges(childNode.categories, diff.childCategories);

        String calcName = childNode.fundingSourceRef.availableBalanceCalculation;
        processingBalanceFactory.calculateAvailableBalance(
                calcName, parentNode.target, parentNode.balances);

        processingBalanceFactory.calculateAvailableBalance(
                calcName, childNode.target, childNode.balances);

        processingBalanceFactory.calculateAvailableBalance(calcName, parentNode.categories);
        processingBalanceFactory.calculateAvailableBalance(calcName, childNode.categories);
    }

    void writeHistory(ResponseGroup responseGroup) {
        for (ResponseItem responseItem: responseGroup.responseItems) {
            TransientProcessingHistory history = responseItem.financeOutput.history;
            generateHistory(history.decision, history.fpc, history.item, responseGroup.currentNodeRef, responseGroup.eventType, history.parentDiff);
        }
    }

    BalancesDifferences getReverseDiff(BalancesDifferences forwardDiff) {
        BalancesDifferences reverseDiff = new BalancesDifferences();
        reverseDiff.parentDiff = forwardDiff.parentDiff;
        reverseDiff.childDiff = forwardDiff.childDiff;
        reverseDiff.parentCategories = forwardDiff.parentCategories;
        reverseDiff.childCategories = forwardDiff.childCategories;

        return reverseDiff;
    }

    void validateFinancialItem(RequestGroup requestGroup, FinanceItem item, FundingParentChild fpc,
                               EBusinessEventType eventType,
                               String sourceType) {
        FundingNode parentNode = fpc.parent;
        FundingNodeChild childNode = fpc.child;
        String finsysName = childNode.fundingSourceRef.financialSystemRef.name;
        BalancesDifferences diff = new BalancesDifferences();

        FinanceDecision decision = decisionManager.getFinanceDecisions(eventType, sourceType, finsysName, item.isReimbursable, item.isReversal);
        validateDecision(decision, item, childNode);

        if (!item.errors.isEmpty() && requestGroup.throwExceptionOnError) {
            throw new ApplicationException(String.join(", ", item.errors));
        }
        // process each event to accumulate final obligation/commitment tallies to verify within target range
        applyProcessors(requestGroup, item, fpc, diff, decision, new FinanceOutput());

        applyBalanceChanges(parentNode, childNode, diff);

        validateAvailableBalance(childNode, parentNode, diff);

    }

    public void validateDecision(FinanceDecision decision, FinanceItem item, FundingNodeChild childNode) {
        if (decision == null) {
            throw new ApplicationException("No finance decision found for item line number - " + item.lineNumber);
        }
        if (!statusIsValid(item, decision, childNode)) {
            return;
        }
        if ((EFundingSourceSubType.SUPPLEMENTAL == childNode.fundingSourceRef.subType) && item.isStocked) {
            item.errors.add("Supplemental funds may only be used for non-stocked items.");
        }

    }

    public void validateAvailableBalance(FundingNodeChild childNode, FundingNode parentNode, BalancesDifferences diff) {
        MonetaryValue availableBalance;
        String message = null;

        FundingCategory modifiedCategoryLowestAvailableBalanceChild = getModifiedCategoryWithLowestAvailableBalance(childNode.categories, diff.childCategories);

        if (modifiedCategoryLowestAvailableBalanceChild == null) {
            // there were no changes to the balances
            return;
        }
        if (modifiedCategoryLowestAvailableBalanceChild.target != null && modifiedCategoryLowestAvailableBalanceChild.target.notEqualZero()) {
            availableBalance = modifiedCategoryLowestAvailableBalanceChild.balances.availableBalance;
            message = "Expense category " + modifiedCategoryLowestAvailableBalanceChild.commodityCodeRef.code;
        } else if (childNode.target != null && childNode.target.notEqualZero()) {
            availableBalance = childNode.balances.availableBalance;
            message = "Expense Center " + childNode.name;
        } else {
            FundingCategory modifiedCategoryLowestAvailableBalanceParent = getModifiedCategoryWithLowestAvailableBalance(parentNode.categories, diff.parentCategories);
            if (modifiedCategoryLowestAvailableBalanceParent.target != null && modifiedCategoryLowestAvailableBalanceParent.target.notEqualZero()) {
                availableBalance = modifiedCategoryLowestAvailableBalanceParent.balances.availableBalance;
                message = "Project category " + modifiedCategoryLowestAvailableBalanceParent.commodityCodeRef.code;
            } else {
                availableBalance = parentNode.balances.availableBalance;
                message = "Expense Center " + parentNode.name;
            }
        }
        if (availableBalance.lessThanZero()) {
            throw new FinanceUpdateException("There are insufficient funds available to process this transaction. " + message);
        }
    }

    FundingCategory getModifiedCategoryWithLowestAvailableBalance(List<FundingCategory> childCategories, List<FundingCategory> diffCategories) {
        MonetaryValue zero = new MonetaryValue();

        FundingCategory lowest = null;
        for (FundingCategory diff: diffCategories) {
            if (childCategories != null) {
                Optional<FundingCategory> modifiedCategoryFindResult = childCategories.stream().filter(
                                childCat -> diff.commodityCodeRef.id.equals(childCat.commodityCodeRef.id))
                        .findFirst();
                if (modifiedCategoryFindResult.isPresent()) {
                    FundingCategory modifiedCategory = modifiedCategoryFindResult.get();
                    if (lowest == null || (modifiedCategory.target.compareTo(zero) > 0
                            && modifiedCategory.balances.availableBalance.compareTo(lowest.balances.availableBalance) < 0)) {
                        lowest = modifiedCategory;
                    }
                }
            }
        }
        return lowest;
    }

    void persistOutput(List<ResponseGroup> responseGroups) {
        for (ResponseGroup responseGroup : responseGroups) {
            for (ResponseItem responseItem : responseGroup.responseItems) {
                Credit credit = responseItem.financeOutput.credit;
                if (credit != null) {
                    creditDao.insert(credit);
                }
                Commitment commitment = responseItem.financeOutput.commitment;
                if (commitment != null) {
                    commitmentDao.insert(commitment);
                }
                Expense expense = responseItem.financeOutput.expense;
                if (expense != null) {
                    expenseDao.insert(expense);
                }
                NSale nSale = responseItem.financeOutput.nSale;
                if (nSale != null) {
                    nSaleDao.insert(nSale);
                }
                Obligation obligation = responseItem.financeOutput.obligation;
                if (obligation != null) {
                    obligationDao.insert(obligation);
                }
                RSale rSale = responseItem.financeOutput.rSale;
                if (rSale != null) {
                    rSaleDao.insert(rSale);
                }
            }
        }
    }

    void callUpdate(FundingNode parentNode, FundingNodeChild childNode, BalancesDifferences diff, boolean overrideFundsAvailabilityCheck) {
        long updateCount = fundingNodeDao.safeUpdate(parentNode);

        if (updateCount != 1) {
            int retries = 2;
            int i = 0;
            boolean updated = false;

            while (i < retries) {
                if (retryUpdate(parentNode, childNode, diff, overrideFundsAvailabilityCheck)) {
                    updated = true;
                    break;
                }
                i++;
            }
            if (!updated) {
                throw new ApplicationException("Funds updated by another user. Please try again.");
            }
        }
    }

    boolean retryUpdate(FundingNode parentNode, FundingNodeChild childNode, BalancesDifferences diff, boolean overrideFundsAvailabilityCheck) {
        parentNode = fundingNodeDao.findById(parentNode.getId());

        applyBalanceChanges(parentNode, childNode, diff);
        try {
            validateAvailableBalance(childNode, parentNode, diff);
        } catch (FinanceUpdateException financeUpdateException) {
            if (!(overrideFundsAvailabilityCheck &&
                    EFundingSourceSubType.MEMORANDUM.equals(childNode.fundingSourceRef.subType))) {
                throw financeUpdateException;
            }
        }
        long updateCount = fundingNodeDao.safeUpdate(parentNode);

        boolean successful = false;
        if (updateCount == 1) {
            successful = true;
        }
        return successful;
    }

    void processFinanceItem(RequestGroup requestGroup,
                            FinanceItem item,
                            FundingParentChild fpc,
                            EBusinessEventType eventType,
                            String sourceType,
                            ResponseGroup responseGroup,
                            BalancesDifferences diff) {

        FinanceOutput financeOutput = retrieveOutput(requestGroup, item, fpc, eventType, sourceType, diff);

        ResponseItem responseItem = new ResponseItem();
        responseItem.item = item;
        responseItem.financeOutput = financeOutput;
        responseGroup.responseItems.add(responseItem);
    }

    public FinanceOutput retrieveOutput(RequestGroup requestGroup, FinanceItem item, FundingParentChild fpc,
                                        EBusinessEventType eventType, String sourceType, BalancesDifferences diff) {
        boolean isReimbursable = item.isReimbursable;
        boolean isReversal = item.isReversal;

        FundingNodeChild childNode = fpc.child;
        String finsysName = childNode.fundingSourceRef.financialSystemRef.name;

        FinanceDecision decision = decisionManager.getFinanceDecisions(eventType, sourceType, finsysName, isReimbursable, isReversal);
        validateDecision(decision, item, childNode);
        FinanceOutput financeOutput = new FinanceOutput();
        FinanceRequestData financeRequestData = requestData.getFinanceRequestData();
        financeRequestData.documentId = item.documentNumber;
        financeRequestData.balances = diff.parentDiff;

        if (item.isReimbursable) {
            applyProcessors(requestGroup, item, fpc, diff, decision, financeOutput);
        }

        financeOutput.history = new TransientProcessingHistory(decision, fpc, item, diff.parentDiff);

        return financeOutput;
    }

    private void applyProcessors(RequestGroup requestGroup, FinanceItem item, FundingParentChild fpc,
                                 BalancesDifferences diff, FinanceDecision decision, FinanceOutput financeOutput) {
        List<String> actions = decision.actions;
        List<IFinanceProcessor> financeProcessors = getFinanceProcessors(actions);

        for (IFinanceProcessor processor : financeProcessors) {
            processor.process(diff, item, fpc);
            processor.generateOutput(requestGroup, item, fpc, financeOutput);
        }
    }

    boolean statusIsValid(FinanceItem item, FinanceDecision decision, FundingNodeChild childNode) {
        boolean response = false;
        childNode.setStatus();
        switch (childNode.status) {
            case CLOSED:
                if (decision.allowActionAfterClosed) {
                    response = true;
                } else {
                    item.errors.add("Funding is closed");
                }
                break;
            case EXPIRED:
                if (decision.allowActionAfterExpired) {
                    response = true;
                } else {
                    item.errors.add("Funding is expired");
                }
                break;
            case RETIRED:
                if (decision.allowActionAfterRetired) {
                    response = true;
                } else {
                    item.errors.add("Funding is retired");
                }
                break;
            default:
                response = true;

        }
        return response;
    }

    private void generateHistory(FinanceDecision decision, FundingParentChild fpc, FinanceItem item,
                                 OrganizationRef currentNodeRef, EBusinessEventType eventType, Balances parentDiff) {
        businessEventProcessor.handleEvent(this, businessEvent -> {
            businessEvent.microservice = EMicroservice.Finance;
            businessEvent.businessEventType = eventType;

            businessEvent.documentId = item.documentNumber;
            businessEvent.fiscalYear = item.fiscalYear;
            businessEvent.managedByNodeRef = currentNodeRef;
            FinanceBusinessEvent financeBusinessEvent = new FinanceBusinessEvent();
            businessEvent.financeBusinessEvent = financeBusinessEvent;
            financeBusinessEvent.decision = decision;
            if (item.fmFinanceItem != null) {
                financeBusinessEvent.workRequirementNumber = item.fmFinanceItem.workRequirementNumber;
                financeBusinessEvent.contractNumber = item.fmFinanceItem.contractNumber;
                financeBusinessEvent.projectNumber = item.fmFinanceItem.projectNumber;
                financeBusinessEvent.projectContractType = item.fmFinanceItem.projectContractType;
                financeBusinessEvent.fmOrgCode = item.fmFinanceItem.fmOrgCode;
                financeBusinessEvent.fmOrgName = item.fmFinanceItem.fmOrgName;
            }
            String fundingSourceId = null;
            if (fpc.parent != null) {
                financeBusinessEvent.projectCenterRef = fpc.parent.getRef();
                if (!ListUtil.isEmpty(fpc.parent.fundingSourceRefs)) {
                    fundingSourceId = fpc.parent.fundingSourceRefs.get(0).id;
                }
            } else if (fpc.child != null) {
                financeBusinessEvent.expenseCenterRef = fpc.child.getRef();
                fundingSourceId = fpc.child.fundingSourceRef.id;
            } else {
                throw new ApplicationException("There is missing data when creating a history event.");
            }
            if (fundingSourceId != null) {
                FundingSource fundingSource = fundingSourceDao.findById(fundingSourceId);
                financeBusinessEvent.fundCode = fundingSource.sloa.fundCode;
            }
            businessEvent.financeBusinessEvent = financeBusinessEvent;
            addFmEventData(businessEvent, item, parentDiff);
            return null;
        });
    }

    void addFmEventData(BusinessEventHistory businessEvent, FinanceItem item, Balances parentDiff) {
        FmFinanceItem fmFinanceItem = item.fmFinanceItem;

        if (fmFinanceItem != null) {
            FinanceBusinessEvent financeBusinessEvent = businessEvent.financeBusinessEvent;
            financeBusinessEvent.workRequirementNumber = fmFinanceItem.workRequirementNumber;
            financeBusinessEvent.projectNumber = fmFinanceItem.projectNumber;
            financeBusinessEvent.contractNumber = fmFinanceItem.contractNumber;
            financeBusinessEvent.projectContractType = fmFinanceItem.projectContractType;
            financeBusinessEvent.fmOrgCode = fmFinanceItem.fmOrgCode;
            financeBusinessEvent.fmOrgName = fmFinanceItem.fmOrgName;
            financeBusinessEvent.financeItem = item;
            financeBusinessEvent.amount = item.amount;
            financeBusinessEvent.quantity = item.quantity;
            financeBusinessEvent.total = item.getCost();
            financeBusinessEvent.balanceUpdates = parentDiff;
        }
    }


    List<IFinanceProcessor> getFinanceProcessors(List<String> actions) {

        List<IFinanceProcessor> processors = new ArrayList<>();
        for (String action : actions) {
            IFinanceProcessor processor = cdiUtil.getNamedClass(action, IFinanceProcessor.class);
            processors.add(processor);
        }

        return processors;
    }

    public List<FundingNodeRef> checkForNegativeFundsNotification(List<ResponseGroup> responseGroups) {
        List<FundingNodeRef> negativeBalanceNodeRefs = new ArrayList<>();
        for (ResponseGroup group : responseGroups) {
            for (ProcessingBalance processingBalance : group.endingBalances) {
                Balances balances = processingBalance.fundingNode.balances;
                FundingNodeRef fundingNodeRef = group.fundingNodeRef;

                if (fundingNodeRef.target != null && balances.total.compareTo(fundingNodeRef.target) > 0) {
                    negativeBalanceNodeRefs.add(fundingNodeRef);
                }
            }
        }
        return negativeBalanceNodeRefs;
    }

    public List<FinanceDecision> getAllFinanceDecisionData() {
        List<? extends FinanceDecision> list = financeDecisionDao.findAll();
        return (List<FinanceDecision>) list;
    }

    public void insertOutputDataRequest(OutputDataRequest outputDataRequest) {
        outputDataRequestDao.insert(outputDataRequest);
    }
}
