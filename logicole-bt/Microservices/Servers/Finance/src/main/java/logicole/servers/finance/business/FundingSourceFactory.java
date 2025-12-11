package logicole.servers.finance.business;

import logicole.common.datamodels.MonetaryValue;
import logicole.common.datamodels.communications.finance.gfebs.GfebsIngestWrapper;
import logicole.common.datamodels.finance.AvailableBalanceConfiguration;
import logicole.common.datamodels.finance.EFundingSourceFieldType;
import logicole.common.datamodels.finance.EFundingStatus;
import logicole.common.datamodels.finance.FundingNode;
import logicole.common.datamodels.finance.FundingNodeConfig;
import logicole.common.datamodels.finance.FundingNodeRef;
import logicole.common.datamodels.finance.FundingSourceField;
import logicole.common.datamodels.finance.FundingSourceFieldConfig;
import logicole.common.datamodels.finance.GfebsWrapper;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceFieldName;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceType;
import logicole.common.datamodels.finance.fundingsource.FundingSource;
import logicole.common.datamodels.finance.fundingsource.FundingSourceWrapper;
import logicole.common.datamodels.finance.fundingsource.SLOA;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.referencedata.MainAccountTemplate;
import logicole.common.datamodels.general.Configuration;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.exception.InvalidDataException;
import logicole.common.general.util.DateUtil;
import logicole.servers.finance.business.ingest.FundingSourceHashGenerator;
import logicole.servers.finance.business.utils.FinanceCommonUtil;
import logicole.servers.finance.business.utils.FundingSourceUtils;
import logicole.servers.finance.dao.FundingNodeDao;
import logicole.servers.finance.dao.FundingSourceDao;
import logicole.servers.finance.dao.MainAccountTemplateDao;
import org.apache.commons.collections4.CollectionUtils;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@ApplicationScoped
public class FundingSourceFactory {
    @Inject
    private FinanceAdminManager financeAdminManager;
    @Inject
    private FinanceCommonUtil financeCommonUtil;
    @Inject
    private FundingSourceManager fundingSourceManager;
    @Inject
    private FundingNodeManager fundingNodeManager;
    @Inject
    private FundingSourceHashGenerator fundingSourceHashGenerator;
    @Inject
    private FundingSourceDao fundingSourceDao;
    @Inject
    private MainAccountTemplateDao mainAccountTemplateDao;
    @Inject
    private FundingNodeDao fundingNodeDao;
    @Inject
    private FundingSourceUtils fundingSourceUtils;

    private static final String ACCOUNTING = "ACCOUNTING";
    private static final String ARMY = "021";
    private static final String GIFT = "8927";
    private static final String NOYR = "X";
    private static final String REIMBURSABLE = "R";
    private static final String SLOA = "SLOA";
    private static final String GFEBS_FINANCIAL_SYSTEM_ID_CONFIGURATION = "gfebsFinancialSystemId";
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("M/d/[uuuu][uu]");

    public FundingSource createFundingSource(FundingSource fundingSource) {
        String startFiscalYear = fundingSource.startFiscalYear;
        return createFundingSource(fundingSource, startFiscalYear, true);
    }

    public FundingSource createFundingSource(FundingSource fundingSource, String startFiscalYear, boolean copyTarget) {

        FundingSource newFundingSource = new FundingSource();
        FinancialSystem financialSystem = financeAdminManager.getFinancialSystemById(fundingSource.financialSystemRef.id);

        fundingSource.financialSystemRef = financialSystem.getRef();

        newFundingSource.name = fundingSource.name;
        newFundingSource.description = fundingSource.description;
        if (fundingSource.managedByNodeRef == null || fundingSource.managedByNodeRef.id ==null) {
            newFundingSource.owningOrg = fundingSource.owningOrg;
            newFundingSource.managedByNodeRef = fundingSource.owningOrg;
        } else {
            newFundingSource.owningOrg = fundingSource.managedByNodeRef;
            newFundingSource.managedByNodeRef = fundingSource.managedByNodeRef;
        }
        newFundingSource.type = fundingSource.type;
        newFundingSource.subType = fundingSource.subType;
        newFundingSource.duration = fundingSource.duration;
        newFundingSource.isRollover = fundingSource.isRollover;

        newFundingSource.startFiscalYear = startFiscalYear;
        int startFYInt = Integer.parseInt(startFiscalYear);

        newFundingSource.beginDate = financeCommonUtil.getBeginDate(startFiscalYear, financialSystem);
        newFundingSource.endDate = financeCommonUtil.getEndDate(startFiscalYear, financialSystem, fundingSource.duration);

        String endFiscalYear = financeCommonUtil.getEndFiscalYear(startFYInt, newFundingSource.duration);
        newFundingSource.endFiscalYear = endFiscalYear;
        Date expiredDate = financeCommonUtil.getExpiredDate(endFiscalYear, financialSystem);
        newFundingSource.retiredDate = null;
        newFundingSource.expiredDate = expiredDate;
        newFundingSource.closedDate = financeCommonUtil.getClosedDate(endFiscalYear, financialSystem);


        newFundingSource.memorandumReason = fundingSource.memorandumReason;
        if (copyTarget) {
            newFundingSource.target = fundingSource.target;
        }
        newFundingSource.financialSystemRef = fundingSource.financialSystemRef;
        newFundingSource.sloa = fundingSource.sloa;
        newFundingSource.financialSystemFields = fundingSource.financialSystemFields;
        newFundingSource.availableBalanceCalculation = getAvailableBalanceCalculation(newFundingSource, financialSystem);

        List<FundingSourceFieldConfig> fieldConfigList = financialSystem.fields;

        for (FundingSourceFieldConfig field : fieldConfigList) {
            if (field.autoGenerate) {
                buildField(newFundingSource, field);
            }
        }
        newFundingSource.fundIdentification = fundingSource.fundIdentification;
        return newFundingSource;
    }

    void buildField(FundingSource fundingSource, FundingSourceFieldConfig field) {
        if (field.autoGenerate) {
            Class[] argTypes = new Class[]{FundingSource.class};
            try {
                Method method = getClass().getDeclaredMethod(field.generateMethod, argTypes);
                String newValue = (String) method.invoke(this, fundingSource);
                if (field.type.equals(EFundingSourceFieldType.ACCOUNTING.toString())) {
                    fundingSource.setFinancialSystemField(field.name, newValue);
                } else if (field.type.equals(EFundingSourceFieldType.SLOA.toString())) {
                    fundingSource.sloa.setProperty(field.name, newValue);
                }
            } catch (NoSuchMethodException | IllegalAccessException | InvocationTargetException | NoSuchFieldException e) {
                throw new ApplicationException(e);
            }
        }
    }

    String getAvailableBalanceCalculation(FundingSource fs, FinancialSystem financialSystem) {
        String fundCode = fs.sloa.fundCode;
        String calculation = financialSystem.defaultAvailableBalanceCalculation;

        for (AvailableBalanceConfiguration abc : financialSystem.availableBalanceConfigurations) {
            if (abc.codes.contains(fundCode)) {
                calculation = abc.name;
                break;
            }
        }
        return calculation;
    }

    public String createGfebsFund(FundingSource fundingSource) {
        String durationStr = fundingSource.duration > 0 ? String.valueOf(fundingSource.duration) : "X";
        String reimbursableStr = REIMBURSABLE.equals(fundingSource.sloa.reimbursable) ? "A" : "D";
        String fiscalYearStr = NOYR.equals(fundingSource.sloa.availabilityType) ? "XX" :
                fundingSource.startFiscalYear.substring(2);
        String limitCodeStr = this.lookupLimitCode(fundingSource);
        String retval;
        if (ARMY.equals(fundingSource.sloa.departmentRegular) || GIFT.equals(fundingSource.sloa.mainAccountCode)) {
            retval = fundingSource.sloa.mainAccountCode.substring(0,4) + durationStr.substring(0,1) +
                    limitCodeStr.substring(0,1) + reimbursableStr.substring(0,1) + fiscalYearStr;
        } else {
            retval = fundingSource.sloa.mainAccountCode.substring(0,4) + limitCodeStr.substring(0,1) +
                    durationStr.substring(0,1) + reimbursableStr.substring(0,1) + fiscalYearStr;
        }
        return retval;
    }

    String lookupLimitCode(FundingSource fundingSource) {
        String retval = "  ";
        List<MainAccountTemplate> templates =
                financeAdminManager.getMacTemplatesByDuration(fundingSource.owningOrg.nodeIdentifier,
                        fundingSource.financialSystemRef.name, fundingSource.sloa.mainAccountCode, fundingSource.duration);

        for (MainAccountTemplate template : templates) {
            if (((template.fiscalYear == null || template.fiscalYear.equals("") || template.fiscalYear.equals("0")) ||
                    template.fiscalYear.equals(fundingSource.startFiscalYear)) &&
                    template.duration.equals(fundingSource.duration) &&
                    template.fundCodeRef.code.equals(fundingSource.sloa.fundCode) &&
                    template.subAllocationHolderRef.code.equals(fundingSource.sloa.subAllocationHolder)) {
                if (template.subAllocationHolderRef.limitCode == null || template.subAllocationHolderRef.limitCode.equals("")) {
                    retval = "0";
                } else {
                    retval = template.subAllocationHolderRef.limitCode;
                }
            }
        }

        return retval;
    }

    List<FundingSourceFieldConfig> filterFieldList(List<FundingSourceFieldConfig> list, EFundingSourceFieldType typeFilter) {
        List<FundingSourceFieldConfig> retVal = new ArrayList<>();
        if (list != null && !list.isEmpty()) {
            for (FundingSourceFieldConfig field : list) {
                if (field.type.equals(typeFilter.toString())) {
                    retVal.add(field);
                }
            }
        }
        return retVal;
    }

    public FundingSource newFundingSource(EFundingSourceType type, EFundingSourceSubType subType, String financialSystemId) {
        FundingSource newFundingSource = new FundingSource();
        newFundingSource.type = type;
        newFundingSource.subType = subType;
        newFundingSource.status = EFundingStatus.ACTIVE;

        FinancialSystem finsys = financeAdminManager.getFinancialSystemById(financialSystemId);
        newFundingSource.financialSystemRef = finsys.getRef();
        List<FundingSourceFieldConfig> fieldConfigList = finsys.fields;

        List<FundingSourceFieldConfig> accountingFields = filterFieldList(fieldConfigList, EFundingSourceFieldType.ACCOUNTING);
        for (FundingSourceFieldConfig field : accountingFields) {
            FundingSourceField newField = new FundingSourceField();
            newField.name = field.name;
            newField.value = field.defaultValue;
            newFundingSource.financialSystemFields.add(newField);
        }

        FundingNodeConfig fundingNodeConfig = fundingNodeManager.getFundingNodeConfigByType(financialSystemId, type, subType);
        if (fundingNodeConfig == null) {
            throw new ApplicationException(String.format("Could not find FundingNodeConfig for - %s, %s, %s", finsys.name, type, subType));
        }
        if (fundingNodeConfig.hasSLOA) {
            newFundingSource.sloa = new SLOA();
            List<FundingSourceFieldConfig> sloaFields = filterFieldList(fieldConfigList, EFundingSourceFieldType.SLOA);
            for (FundingSourceFieldConfig field : sloaFields) {
                if (!field.defaultValue.isEmpty()) {
                    try {
                        newFundingSource.sloa.setProperty(field.name, field.defaultValue);
                    } catch (NoSuchFieldException e) {
                        throw new InvalidDataException("set default value: sloa field not found " + field.name);
                    } catch (IllegalAccessException e) {
                        throw new InvalidDataException("set default value: error setting sloa field " +
                                field.name + "=" + field.defaultValue);
                    }
                }
            }
        }
        newFundingSource.setStatus();
        return newFundingSource;
    }

    public void createFundingSource(GfebsWrapper gfebsWrapper) {
        GfebsIngestWrapper gfebsIngestWrapper = gfebsWrapper.ingestWrapper;
        Configuration gfebsFinancialSystem = financeAdminManager.getConfigurationValue(GFEBS_FINANCIAL_SYSTEM_ID_CONFIGURATION);
        FinancialSystem financialSystem = financeAdminManager.getFinancialSystemById(gfebsFinancialSystem.value);

        gfebsIngestWrapper.fundingSourceDocument.wbsElements.forEach(element -> {
            element.responsibleCostCenter.forEach(costCenter -> {
                costCenter.detail.forEach(detail -> {
                    FundingSource fundingSource = new FundingSource();
                    fundingSource.availableBalanceCalculation = "defaultAvailableBalanceCalculator";
                    fundingSource.type = EFundingSourceType.APPROPRIATION;
                    fundingSource.subType = getSubTypeFromDescription(detail.shortDescription);
                    fundingSource.financialSystemRef = financialSystem.getRef();
                    fundingSource.owningOrg = gfebsIngestWrapper.organizationRef;
                    int startFyInt = getStartFiscalYear(detail.fund);
                    fundingSource.startFiscalYear = Integer.toString(startFyInt);
                    int duration = getDuration(detail.fund);
                    if (duration == 0) {
                        fundingSource.sloa.programYear = fundingSource.startFiscalYear;
                    }
                    fundingSource.duration = duration;
                    fundingSource.endFiscalYear = financeCommonUtil.getEndFiscalYear(startFyInt, duration);
                    fundingSource.beginDate = financeCommonUtil.getBeginDate(fundingSource.startFiscalYear, financialSystem);
                    fundingSource.endDate = financeCommonUtil.getEndDate(fundingSource.startFiscalYear, financialSystem, fundingSource.duration);

                    Date expiredDate = financeCommonUtil.getExpiredDate(fundingSource.endFiscalYear, financialSystem);
                    fundingSource.expiredDate = expiredDate;
                    fundingSource.closedDate = financeCommonUtil.getClosedDate(fundingSource.endFiscalYear, financialSystem);
                    fundingSource.retiredDate = null;
                    fundingSource.sloa.fundingCenter = detail.fundsCenter;
                    fundingSource.sloa.projectIdentifier = detail.wbsElement;
                    fundingSource.sloa.costCenter = detail.requestingCostCenter;
                    fundingSource.sloa.functionalArea = detail.functionalArea;
                    fundingSource.sloa.subAccount = financialSystem.getDefaultValue("subAccount");
                    fundingSource.sloa.agencyDisbursingId = financialSystem.getDefaultValue("agencyDisbursingId");
                    fundingSource.sloa.agencyAccountingId = financialSystem.getDefaultValue("agencyAccountingId");
                    fundingSource.sloa.businessEventType = financialSystem.getDefaultValue("businessEventType");
                    fundingSource.target = detail.availableBudget;
                    String mac = detail.fund.substring(0, 4);
                    fundingSource.sloa.mainAccountCode = mac;
                    String limitCode = detail.fund.substring(4, 6);
                    String billedServiceCode = gfebsIngestWrapper.organizationRef.nodeIdentifier.substring(0, 1);

                    MainAccountTemplate template = mainAccountTemplateDao.findTemplate(
                            mac,
                            fundingSource.financialSystemRef.id,
                            fundingSource.duration,
                            fundingSource.startFiscalYear,
                            billedServiceCode,
                            limitCode);

                    if (template == null) {
                        throw new ApplicationException(
                                String.format("Could not find main account template: mac - %s, finsys id - %s, duration - %s, startFY - %s, billedServiceCode - %s, limitCode - %s",
                                        mac, fundingSource.financialSystemRef.id, fundingSource.duration, fundingSource.startFiscalYear, billedServiceCode, limitCode));
                    }
                    fundingSource.sloa.fundCode = template.fundCodeRef.code;
                    fundingSource.sloa.subAllocationHolder = template.subAllocationHolderRef.code;
                    fundingSource.sloa.mainAccountType = template.mainAccountTypeRef.code;
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.BILLED_SERVICE_CODE.displayText, "W"));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.LIMIT_CODE.displayText, limitCode));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.PROJECT_DESCRIPTION.displayText, detail.shortDescription));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.FUND_ID.displayText, detail.fund));
                    fundingSource.association = detail.fundedProgram;
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.FUNDED_PROGRAM.displayText, detail.fundedProgram));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.RESPONSIBLE_COST_CENTER.displayText, detail.responsibleCostCenter));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.REQUESTING_COST_CENTER.displayText, detail.requestingCostCenter));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.COST_CENTER_NON_OUID.displayText, detail.requestingCostCenterNonOUID));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.COST_CENTER_DESCRIPTION.displayText, detail.reqCostCenterDescription));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.COST_CENTER_COUNTRY.displayText, detail.reqCostCenterCountry));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.COST_CENTER_NAME3.displayText, detail.reqCostCenterName3));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.COST_CENTER_NAME4.displayText, detail.reqCostCenterName4));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.COST_CENTER_POSTAL_CODE.displayText, detail.reqCostCenterPostalCode));
                    fundingSource.financialSystemFields.add(new FundingSourceField(EFundingSourceFieldName.BUSINESS_PARTNER_NUMBER.displayText, detail.bpn));
                    fundingSource.uniqueHash = fundingSourceHashGenerator.generateWBS(fundingSource);
                    persistFundingSource(fundingSource, gfebsWrapper.buyerNodeRef, null);

                });
            });
        });
    }

    void persistFundingSource(FundingSource fundingSource, OrganizationRef buyerNodeRef, List<FundingNodeRef> relatedExpenseCenters) {
        FundingSource match = null;
        if (fundingSource.uniqueHash != 0) {
            match = fundingSourceDao.findByUniqueHash(fundingSource.uniqueHash);
        }
        FundingNodeConfig fundingNodeConfig = fundingNodeManager.getFundingNodeConfigByType(
                fundingSource.financialSystemRef.id,
                fundingSource.type,
                fundingSource.subType);

        String hashString = Integer.toString(fundingSource.uniqueHash);

        // hashString will equal association when this is a GFEBS Administrative Appropriation with a null/empty funded program field
        if (match == null || hashString.equals(fundingSource.association)) {
            validateWbs(fundingSource);
            if (processExistingFundedProgram(fundingSource, buyerNodeRef, fundingNodeConfig)) {
                return;
            }
            fundingSource.isRollover = fundingNodeConfig.rolloverDefaultValue;
            fundingSource.setStatus();
            fundingSourceDao.insert(fundingSource);

            FundingSourceWrapper wrapper = new FundingSourceWrapper();
            wrapper.fundingSource = fundingSource;
            wrapper.buyer = buyerNodeRef;
            wrapper.relatedExpenseCenters = relatedExpenseCenters;
            fundingNodeManager.autoGenerateParentNode(fundingSource, fundingNodeConfig, wrapper);
        } else {
            match.setStatus();
            match.validateActiveStatus();
            // if the target matches & previous values in incoming WBS are the same then we ignore.
            if (match.target.equals(fundingSource.target)) {
                int incomingWbsHash = fundingSourceHashGenerator.generateHash(fundingSource);
                int existingWbsHash = fundingSourceHashGenerator.generateHash(match);

                if (incomingWbsHash != existingWbsHash) {
                    throw new ApplicationException("Only the target can change in the current Fiscal Year.");
                }
            } else {
                processTargetUpdate(fundingSource, match);
            }
        }
    }

    private void processTargetUpdate(FundingSource fundingSource, FundingSource match) {
        if (this.fundingSourceManager.isProjectCenterExists(match)) {
            FundingSourceWrapper wrapper = new FundingSourceWrapper();
            wrapper.fundingSource = match;
            fundingSourceManager.updateFundingSource(wrapper, true);
        }

        MonetaryValue currentTarget = match.target;
        MonetaryValue newTarget = fundingSource.target;

        if (!fundingNodeManager.targetUpdateAllowed(match.getId(), newTarget)) {
            throw new ApplicationException("Project center utilization is higher than the new target");
        }
        match.target = fundingSource.target;
        fundingSourceDao.update(match);
        FundingSourceWrapper wrapper = new FundingSourceWrapper();
        wrapper.fundingSource = match;
        fundingSourceManager.checkForUpdatedTarget(wrapper, currentTarget, newTarget);
    }

    boolean processExistingFundedProgram(FundingSource fundingSource, OrganizationRef buyerNodeRef, FundingNodeConfig fundingNodeConfig) {
        if (!fundingSourceUtils.isFundedProgram(fundingSource)) {
            return false;
        }
        //check if existing funded program
        List<FundingSource> otherFundedPrograms = fundingSourceManager.getActiveFundedPrograms(fundingSource.association);

        if (otherFundedPrograms.isEmpty()) {
            return false;
        }
        // find the project center
        List<FundingNode> foundFundingNodes = null;
        for (FundingSource otherFundedProgram: otherFundedPrograms) {
            foundFundingNodes = fundingNodeManager.getFundingNodesWithFundingSourceId(otherFundedProgram.getId());
            if (foundFundingNodes.isEmpty()) {
                break;
            }
        }

        FundingNode fundedProjectCenter;
        if (CollectionUtils.isEmpty(foundFundingNodes)) {
            return false;
        } else {
            fundedProjectCenter = foundFundingNodes.get(0);
        }

        // Determine if target update is allowed and if expense targets should be reset
        fundingNodeManager.verifyFundedTargetData(fundingSource, fundedProjectCenter);

        fundingSource.setStatus();
        fundingSource = fundingSourceDao.insert(fundingSource);
        // add to project center
        fundedProjectCenter.fundingSourceRefs.add(fundingSource.getRef());

        fundingNodeDao.update(fundedProjectCenter);

        fundingNodeManager.autogenerateChildNode(fundingNodeConfig, fundedProjectCenter, new ArrayList<>(), fundingSource, buyerNodeRef);
        return true;
    }

    public void validateWbs(FundingSource fundingSource) {
        if ((EFundingSourceSubType.SUPPLEMENTAL == fundingSource.subType)
                || (EFundingSourceSubType.LOG == fundingSource.subType)) {
            FundingSource logMatch = fundingSourceDao.getFundingSource(fundingSource.owningOrg.id, EFundingSourceSubType.LOG, fundingSource.startFiscalYear);
            if (EFundingSourceSubType.SUPPLEMENTAL == fundingSource.subType) {
                FundingSource supplementalMatch = fundingSourceDao.getFundingSource(fundingSource.owningOrg.id, EFundingSourceSubType.SUPPLEMENTAL, fundingSource.startFiscalYear);
                if (supplementalMatch != null) {
                    // Unique SUPPLEMENTAL fund (per Site) validation
                    throw new ApplicationException("Only one active SUPPLEMENTAL Fund Appropriation may exist for a given Site per Fiscal Year");
                }
                if (logMatch != null && fundingSource.sloa.mainAccountType.equals(logMatch.sloa.mainAccountType)) {
                    throw new ApplicationException("Supplemental Appropriation is not allowed to match the LOG main account type");
                }
                String mainAccountType = fundingSource.sloa.mainAccountType;
                if (!"OM".equals(mainAccountType) && !"RDTE".equals(mainAccountType)) {
                    throw new ApplicationException("Supplemental Appropriation must have a main account type of OM or RDTE");
                }
            }
            if (EFundingSourceSubType.LOG == fundingSource.subType && logMatch != null) {
                // Unique LOG fund (per Site) validation
                throw new ApplicationException("Only one active LOG Fund Appropriation may exist for a given Site per Fiscal Year");
            }
            // New Fiscal Year validation
            int currentFiscalYear = DateUtil.getCurrentFiscalYear();
            if (Integer.parseInt(fundingSource.startFiscalYear) > currentFiscalYear) {
                OrganizationRef organizationRef = fundingSource.owningOrg;

                FundingSource previousYearFundingSource = fundingSourceDao.getFundingSource(organizationRef.id, fundingSource.subType, String.valueOf(currentFiscalYear));
                // If there is an existing Supplemental fund for the owningOrg with expiredDate > currentDate (Active) then fail it and send a notification.
                if (previousYearFundingSource.expiredDate != null && previousYearFundingSource.expiredDate.after(new Date())) {
                    throw new ApplicationException(fundingSource.subType.displayText + " Fund Appropriation is still Active.");
                    // TODO: Send Notification
                }
            }
        }
    }

    private int getDuration(String fund) {
        int retVal = 0;
        int length = fund.length();
        int durationPosition;
        if (length == 10) {
            durationPosition = 7;
        } else if (length == 9) {
            durationPosition = 5;
        } else {
            throw new ApplicationException("Invalid fund length - " + length);
        }
        String durationStr = fund.substring(durationPosition - 1, durationPosition);
        // if X then use default of 0
        if (!"X".equals(durationStr)) {
            retVal = Integer.parseInt(durationStr);
        }
        return retVal;
    }

    private int getStartFiscalYear(String fund) {
        int length = fund.length();
        String yy = fund.substring(length - 2, length);
        String strDate = "01/01/" + yy;
        LocalDate localDate = LocalDate.parse(strDate, DATE_TIME_FORMATTER);
        return localDate.getYear();
    }

    private EFundingSourceSubType getSubTypeFromDescription(String description) {
        String firstThree = description.substring(0, 3);
        EFundingSourceSubType retVal;
        switch (firstThree) {
            case "GLF":
                retVal = EFundingSourceSubType.LOG;
                break;
            case "SLF":
                retVal = EFundingSourceSubType.SUPPLEMENTAL;
                break;
            default:
                retVal = EFundingSourceSubType.WBS;
        }
        return retVal;
    }
}
