package logicole.servers.finance.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.FinanceBusinessEvent;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.FundingSourceFieldConfig;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceWrapper;
import logicole.common.datamodels.finance.request.EBusinessEventType;
import logicole.common.datamodels.general.EMicroservice;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.FatalProcessingException;
import logicole.common.general.exception.InvalidDataException;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.businessevent.BusinessEventProcessor;
import logicole.servers.finance.business.ingest.FundingSourceHashGenerator;
import logicole.servers.finance.business.utils.DocumentIdUtil;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import logicole.servers.finance.business.utils.FundingSourceUtils;
import logicole.servers.finance.dao.FinancialSystemDao;
import logicole.servers.finance.dao.FundingSourceDao;
import org.apache.commons.collections4.CollectionUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.validation.constraints.NotNull;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class FundingSourceManager extends BaseManager {

    @Inject
    private FinancialSystemDao financialSystemDao;
     @Inject
    private FundingSourceDao fundingSourceDao;
    @Inject
    private FundingSourceFactory fundingSourceFactory;
    @Inject
    private FundingNodeManager fundingNodeManager;
    @Inject
    private BusinessEventProcessor businessEventProcessor;
    @Inject
    private FundingSourceHashGenerator wbsHashGenerator;
    @Inject
    private DocumentIdUtil documentIdUtil;
    @Inject
    FinanceCommonUtil financeCommonUtil;
    @Inject
    FundingSourceUtils fundingSourceUtils;

    public List<FundingSourceFieldConfig> getFinancialSystemFieldConfigList(
            String financialSystemId) {
        return financialSystemDao.getFinancialSystemFieldConfigList(financialSystemId);
    }

    public List<FundingSourceFieldConfig> getFinancialSystemFieldConfigListByType(
            String financialSystemId, String fieldType) {
        return financialSystemDao.getFinancialSystemFieldConfigListByType(financialSystemId, fieldType);
    }

    public boolean isProjectCenterExists(FundingSource fundingSource) {
        List<FundingNode> fundingNodes = fundingNodeManager.getFundingNodesWithFundingSourceId(fundingSource.getId());
        return fundingNodes.size() >= 1;
    }

    public FundingSource createFundingSource(FundingSourceWrapper wrapper) {
        FundingSource fundingSource = wrapper.fundingSource;
        FundingSource newFundingSource;

        FundingNodeConfig config = financeCommonUtil.getFundingNodeConfig(fundingSource);
        if (!config.allowCreate) {
            throw new ApplicationException(String.format("Funding source type: %s, subType: %s not valid for create",
                    fundingSource.type, fundingSource.subType));
        }

        try {
            newFundingSource = fundingSourceFactory.createFundingSource(fundingSource);
        } catch (InvalidDataException e) {
            throw new ApplicationException(String.format("Unable to create funding source: %s", e));
        }

        if (newFundingSource == null) {
            throw new ApplicationException( String.format("Error creating new funding source for type: %s, subType: %s",
                    fundingSource.type, fundingSource.subType));
        }

        List<FundingSource> duplicates = fundingSourceUtils.checkIsDuplicate(newFundingSource);
        fundingSourceFactory.validateWbs(newFundingSource);

        if (duplicates.isEmpty()) {
            newFundingSource.setStatus();
            wrapper.fundingSource = newFundingSource;
            if (config.allowManualFundedProgram) {
                int hash = wbsHashGenerator.generateManual(fundingSource);
                newFundingSource.uniqueHash = hash;
                if (hash != 0) { // if the funded program is not null then no association for manually created appropriations
                    newFundingSource.association = Integer.toString(newFundingSource.uniqueHash);
                }
            }

            fundingSourceFactory.persistFundingSource(newFundingSource, wrapper.buyer, wrapper.relatedExpenseCenters);

            newFundingSource.setStatus();
        } else {
            boolean isDuplicateError = config.isDuplicateError;
            if (isDuplicateError) {
                throw new ApplicationException("Duplicate Record. Duplicate FundingSource processing is not allowed");
            }

            if (duplicates.size() == 1) {
                FundingSource duplicate = duplicates.get(0);
                newFundingSource.setId(duplicate.getId());
                wrapper.fundingSource = newFundingSource;
                updateFundingSource(wrapper);
            } else {
                throw new ApplicationException("Duplicate Records. Duplicate FundingSource processing is not allowed");
            }
        }

        return newFundingSource;
    }

    public FundingSource updateFundingSource(FundingSourceWrapper wrapper) {
        return updateFundingSource(wrapper, false);
    }

    public FundingSource updateFundingSource(FundingSourceWrapper wrapper, boolean overrideIsEditable) {
        FundingSource fundingSource = wrapper.fundingSource;
        String fsId = fundingSource.getId();

        if (fsId == null) {
            throw new FatalProcessingException("No Funding Source document(s) found");
        }

        if (CollectionUtils.isNotEmpty(wrapper.relatedExpenseCenters)) {
            MonetaryValue expenseTotal = new MonetaryValue();
            for (FundingNodeRef expenseCenter : wrapper.relatedExpenseCenters) {
                expenseTotal = expenseTotal.add(expenseCenter.target);
            }

            if (wrapper.fundingSource.target.compareTo(expenseTotal) != 0) {
                throw new FatalProcessingException("Direct and Sales target total must match the parent target.");
            }
        }

        FundingSource updateFundingSource = fundingSourceDao.findById(fsId);
        if (updateFundingSource == null) {
            throw new ApplicationException("No Funding Source document(s) found");
        }

        FundingNodeConfig config = fundingNodeManager.getFundingNodeConfigByType(
                fundingSource.financialSystemRef.id, fundingSource.type, fundingSource.subType);

        if (config == null) {
            throw new ApplicationException(String.format("No configuration found for %s/%s/%s",
                    fundingSource.financialSystemRef.name, fundingSource.type, fundingSource.subType));
        }
        MonetaryValue currentTarget = new MonetaryValue(updateFundingSource.target.getBigDecimalVal());
        MonetaryValue newTarget = new MonetaryValue(fundingSource.target.getBigDecimalVal());
        boolean isFundingSourceEditable = fundingSourceIsEditable(fundingSource, config);

        if (isFundingSourceEditable || (config.allowUpdateOverride != null && config.allowUpdateOverride)) {
            try {
                updateFundingSource = fundingSourceFactory.createFundingSource(fundingSource);
                updateFundingSource.setId(fsId);
                checkForUpdatedTarget(wrapper, currentTarget, newTarget);
                updateFundingSource = fundingSourceDao.update(updateFundingSource);
            } catch (InvalidDataException e) {
                throw new ApplicationException("Unable to get funding source for update: %s", e);
            }
        } else if (!updateFundingSource.target.equals(fundingSource.target)) {
            boolean isTargetEditable = config.isTargetEditable;
            if (overrideIsEditable) {
                isTargetEditable = true;
            }
            if (!isTargetEditable) {
                throw new ApplicationException(String.format("Funding source type: %s, subType: %s not valid for update target",
                        fundingSource.type, fundingSource.subType));
            }

            updateFundingSource.isRollover = fundingSource.isRollover;
            updateFundingSource.target = fundingSource.target;
            checkForUpdatedTarget(wrapper, currentTarget, newTarget);
            updateFundingSource = fundingSourceDao.update(updateFundingSource);

        } else if (updateFundingSource.isRollover != fundingSource.isRollover) {
            if (fundingSource.isActiveStatus()) {
                updateFundingSource.isRollover = fundingSource.isRollover;
                fundingSourceDao.updateRollover(fundingSource.getId(), fundingSource.isRollover);
            }
        }
        wrapper.fundingSource = updateFundingSource;
        updateFundingSource.setStatus();
        return updateFundingSource;
    }

    void checkForUpdatedTarget(FundingSourceWrapper wrapper, MonetaryValue currentTarget, MonetaryValue newTarget) {
        FundingSource fundingSource = wrapper.fundingSource;
        if (!currentTarget.equals(newTarget)) {
            businessEventProcessor.handleEvent(this, businessEvent -> {
                businessEvent.microservice = EMicroservice.Finance;
                businessEvent.documentId = documentIdUtil.getDocumentId(wrapper.fundingSource);
                businessEvent.managedByNodeRef = fundingSource.owningOrg;
                businessEvent.businessEventType = EBusinessEventType.ADJUST_FUND_TARGET;
                businessEvent.fiscalYear = fundingSource.startFiscalYear;
                businessEvent.profileId = getCurrentUser().id;
                businessEvent.userName = getCurrentUser().fullName;

                FinanceBusinessEvent financeBusinessEvent = new FinanceBusinessEvent();
                financeBusinessEvent.total = newTarget.subtract(currentTarget);
                financeBusinessEvent.afterTarget = newTarget;
                financeBusinessEvent.beforeTarget = currentTarget;
                financeBusinessEvent.fundCode = fundingSource.sloa.fundCode;
                businessEvent.financeBusinessEvent = financeBusinessEvent;
            return null;
            });
            fundingNodeManager.cascadeTargetUpdate(wrapper, newTarget);
        }
    }

    public FundingSourceWrapper getNewFundingSource(String financialSystemId, EFundingSourceType type, EFundingSourceSubType subType) {
        FundingSource newFundingSource;
        try {
            newFundingSource = fundingSourceFactory.newFundingSource(type, subType, financialSystemId);
        } catch (InvalidDataException e) {
            throw new FatalProcessingException("Unable to generate new funding source: %s",e );
        }
        newFundingSource.setStatus();
        FundingSourceWrapper wrapper = new FundingSourceWrapper();
        wrapper.fundingSource = newFundingSource;
        FundingNodeConfig config = fundingNodeManager.getFundingNodeConfigByType(financialSystemId, type, subType);
        if (config.includeExpenseCenterUpdate) {
            wrapper.relatedExpenseCenters = fundingNodeManager.getNewExpenseCenters(config.children.get(0).children);
        }
        return wrapper;
    }

    public FundingSourceWrapper getFundingSourceById(String id) {
        FundingSource fundingSource = fundingSourceDao.findById(id);
        FundingNodeConfig config = fundingNodeManager.getFundingNodeConfigByType(
                fundingSource.financialSystemRef.id, fundingSource.type, fundingSource.subType);

        fundingSource.isEditable = fundingSourceIsEditable(fundingSource, config);
        fundingSource.setStatus();

        FundingSourceWrapper wrapper = new FundingSourceWrapper();
        wrapper.fundingSource = fundingSource;
        populateWrapperFundingNodeRefs(wrapper);
        return wrapper;
    }

    void populateWrapperFundingNodeRefs(FundingSourceWrapper wrapper) {
        FundingNodeConfig config = fundingNodeManager.getFundingNodeConfigByType(wrapper.fundingSource.getRef());
        List<FundingNodeRef> refs = new ArrayList<>();
        if (config.includeExpenseCenterUpdate) {
            List<FundingNode> fundingNodes = fundingNodeManager.getFundingNodesWithFundingSourceId(wrapper.fundingSource.getId());
            if (fundingNodes.size() > 0) {
                fundingNodes.get(0).children.stream().forEach(child -> {
                    refs.add(child.getRef());
                });
            }
        }
        wrapper.relatedExpenseCenters = refs;
    }

    public List<String> getAllFundingSourceFiscalYears(@NotNull List<String> owingOrgIds) {
        List<String> startFiscalYears = fundingSourceDao.getStartFiscalYearsByOwningOrg(owingOrgIds);
        List<String> endFiscalYears = fundingSourceDao.getEndFiscalYearsByOwningOrg(owingOrgIds);
        List<Integer> years = new ArrayList<>();
        for (String fy : startFiscalYears) {
            try {
                int year = Integer.parseInt(fy);
                years.add(year);
            } catch (NumberFormatException e) {
                // Do nothing for non-numeric values
                // suppress in Fortify
            }
        }
        for (String fy : endFiscalYears) {
            try {
                int year = Integer.parseInt(fy);
                years.add(year);
            } catch (NumberFormatException e) {
                // Do nothing for non-numeric values
                // suppress in Fortify
            }
        }

        List<String> retval = new ArrayList<>();
        years.sort(Comparator.naturalOrder());
        if (!years.isEmpty()) {
            int start = years.get(0);
            int end = years.get(years.size() - 1);
            if (start > 0 && start <= end) {
                for (int i = start; i <= end; i++) {
                    retval.add(String.valueOf(i));
                }
            }
        }

        return retval;
    }

    public List<FundingSource> getFundingSourceByProgramNameAndFiscalYear(String programName, String fiscalYear) {
        return fundingSourceDao.findByByProgramNameAndFiscalYear(programName, fiscalYear);
    }

    void setStatus(List<FundingSource> sources) {
        for (FundingSource source : sources) {
            source.setStatus();
        }
    }

    public List<FundingSource> getAllFundingSources(String fiscalYear) {
        String currentOrgId = requestData.getCurrentUserRef().currentOrgId;
        List<String> fundingSourceIds = fundingNodeManager.getfundingSourceIds(currentOrgId, fiscalYear);
        List<FundingSource> fundingSources = fundingSourceDao.findByIdsAndYear(fundingSourceIds, currentOrgId, fiscalYear);

        setStatus(fundingSources);
        return fundingSources;
    }

    public List<FundingSource> getActiveFundingSourcesByType(String owningOrgId, EFundingSourceType type, EFundingSourceSubType subType) {
        return fundingSourceDao.findByOwningOrgTypeSubtypeActive(
                owningOrgId, type, subType);

    }

    public List<FundingSource> getExpiredFundingSourcesByType(String owningOrgId, EFundingSourceType type, EFundingSourceSubType subType) {
        return fundingSourceDao.findByOwningOrgTypeSubtypeExpired(
                owningOrgId, type, subType);
    }

    public boolean fundingSourceIsEditable(FundingSource fundingSource, FundingNodeConfig config) {
        return config != null && config.isEditable
                && !fundingNodeManager.hasBeenUsed(fundingSource.getId())
                && fundingSource.isActiveStatus();
    }

    public FundingSource updateFundingSourceStatus(String id, EFundingStatus newStatus) {
        FundingSource fundingSource =  fundingSourceDao.findById(id);
        if (fundingSource == null) {
            throw new FatalProcessingException(String.format("Funding Source not found for status: %s, id: %s", newStatus.displayText, id));
        }

        FundingNodeConfig config = fundingNodeManager.getFundingNodeConfigByType(
                fundingSource.financialSystemRef.id, fundingSource.type, fundingSource.subType);
        if (config == null) {
            throw new FatalProcessingException(String.format("Config not found for Funding source type: %s, subType: %s",
                    fundingSource.type, fundingSource.subType));
        }

        boolean updateAllowed;

        switch (newStatus){
            case RETIRED:
                updateAllowed = Optional.ofNullable(config.allowRetire).orElse(false);
                break;
            case EXPIRED:
                // Expiration applies only to NOYR appropriations, regardless of subtype
                if (fundingSource.endDate != null) {
                    throw new FatalProcessingException("Only NOYR appropriations may be expired.");
                }
                updateAllowed = Optional.ofNullable(config.allowExpire).orElse(false);
                break;
            default:
                throw new FatalProcessingException("Unsupported status update");
        }

        if (!updateAllowed) {
            throw new FatalProcessingException(String.format("Funding source type: %s, subType: %s not valid for status: %s",
                    fundingSource.type, fundingSource.subType, newStatus.displayText));
        }

        return fundingSourceDao.setStatus(fundingSource.getId(), newStatus);
    }

    public FundingSource unRetireFundingSource(String id) {
        FundingSource fundingSource =  fundingSourceDao.findById(id);
        if (fundingSource == null) {
            throw new FatalProcessingException(String.format("Funding Source not found for unretire, id: %s", id));
        }

        FundingNodeConfig config = fundingNodeManager.getFundingNodeConfigByType(
                fundingSource.financialSystemRef.id, fundingSource.type, fundingSource.subType);
        if (config == null) {
            throw new FatalProcessingException(String.format("Config not found for Funding source type: %s, subType: %s",
                    fundingSource.type, fundingSource.subType));
        }

        if (!config.allowRetire) {
            throw new FatalProcessingException(String.format("Funding source type: %s, subType: %s not valid for unretire",
                    fundingSource.type, fundingSource.subType));
        }
        fundingSource.retiredDate = null;
        fundingSource.setStatus();
        FundingSource updated = fundingSourceDao.update(fundingSource);
        return updated;
    }

    public List<FundingSource> getActiveFundedPrograms(String association) {
        return fundingSourceDao.getActiveFundedPrograms(association);
    }

    public boolean checkIsDuplicate(FundingSource fundingSource) {
        return fundingSourceUtils.checkIsDuplicate(fundingSource).isEmpty();
    }
}
