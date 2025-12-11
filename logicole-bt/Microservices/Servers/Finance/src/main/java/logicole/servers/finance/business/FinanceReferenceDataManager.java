package logicole.servers.finance.business;

import com.fasterxml.jackson.databind.ObjectMapper;
import logicole.common.datamodels.PersistedEntity;
import logicole.common.datamodels.finance.ECommodityCodeUsageType;
import logicole.common.datamodels.finance.ERefDataCollectionNames;
import logicole.common.datamodels.finance.FundUsageType;
import logicole.common.datamodels.finance.RefDataList;
import logicole.common.datamodels.finance.fundingsource.EFundingSourceSubType;
import logicole.common.datamodels.finance.referencedata.AccountingClassification;
import logicole.common.datamodels.finance.referencedata.AccountingClassificationRef;
import logicole.common.datamodels.finance.referencedata.BilledServiceCode;
import logicole.common.datamodels.finance.referencedata.BudgetLineItem;
import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.CostCenter;
import logicole.common.datamodels.finance.referencedata.CostCenterRef;
import logicole.common.datamodels.finance.referencedata.FinancialSystem;
import logicole.common.datamodels.finance.referencedata.ForeignCurrency;
import logicole.common.datamodels.finance.referencedata.FundCode;
import logicole.common.datamodels.finance.referencedata.FundIdentification;
import logicole.common.datamodels.finance.referencedata.LineOfAccountingTemplate;
import logicole.common.datamodels.finance.referencedata.MainAccountCode;
import logicole.common.datamodels.finance.referencedata.MainAccountTemplate;
import logicole.common.datamodels.finance.referencedata.MainAccountType;
import logicole.common.datamodels.finance.referencedata.SalesCodeType;
import logicole.common.datamodels.finance.referencedata.SubAllocationHolder;
import logicole.common.datamodels.finance.referencedata.SubClass;
import logicole.common.datamodels.finance.referencedata.TreasuryDepartment;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.business.BaseManager;
import logicole.servers.finance.dao.AccountingClassificationDao;
import logicole.servers.finance.dao.BaseFinanceDao;
import logicole.servers.finance.dao.BilledServiceCodeDao;
import logicole.servers.finance.dao.BudgetLineItemDao;
import logicole.servers.finance.dao.CommodityCodeDao;
import logicole.servers.finance.dao.CostCenterDao;
import logicole.servers.finance.dao.FinancialSystemDao;
import logicole.servers.finance.dao.ForeignCurrencyDao;
import logicole.servers.finance.dao.FundCodeDao;
import logicole.servers.finance.dao.FundIdentificationDao;
import logicole.servers.finance.dao.FundUsageTypeDao;
import logicole.servers.finance.dao.LineOfAccountingTemplateDao;
import logicole.servers.finance.dao.MainAccountCodeDao;
import logicole.servers.finance.dao.MainAccountTemplateDao;
import logicole.servers.finance.dao.MainAccountTypeDao;
import logicole.servers.finance.dao.MemorandumReasonDao;
import logicole.servers.finance.dao.RefDataListDao;
import logicole.servers.finance.dao.SalesCodeTypeDao;
import logicole.servers.finance.dao.SubAllocationHolderDao;
import logicole.servers.finance.dao.SubClassDao;
import logicole.servers.finance.dao.TreasuryDepartmentDao;
import org.apache.commons.collections4.CollectionUtils;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@ApplicationScoped
public class FinanceReferenceDataManager extends BaseManager {
    @Inject
    private AccountingClassificationDao accountingClassificationDao;
    @Inject
    private BilledServiceCodeDao billedServiceCodeDao;
    @Inject
    private BudgetLineItemDao budgetLineItemDao;
    @Inject
    private CommodityCodeDao commodityCodeDao;
    @Inject
    private CostCenterDao costCenterDao;
    @Inject
    private FinancialSystemDao financialSystemDao;
    @Inject
    private FundCodeDao fundCodeDao;
    @Inject
    private ForeignCurrencyDao foreignCurrencyDao;
    @Inject
    private FundUsageTypeDao fundUsageTypeDao;
    @Inject
    private MainAccountCodeDao mainAccountCodeDao;
    @Inject
    private MainAccountTemplateDao mainAccountTemplateDao;
    @Inject
    private MainAccountTypeDao mainAccountTypeDao;
    @Inject
    private MemorandumReasonDao memorandumReasonDao;
    @Inject
    private SalesCodeTypeDao salesCodeTypeDao;
    @Inject
    private SubAllocationHolderDao subAllocationHolderDao;
    @Inject
    private SubClassDao subClassDao;
    @Inject
    private TreasuryDepartmentDao treasuryDepartmentDao;
    @Inject
    private RefDataListDao refDataListDao;
    @Inject
    private FundIdentificationDao fundIdentificationDao;
    @Inject
    private LineOfAccountingTemplateDao lineOfAccountingTemplateDao;

    private Map<String, BaseFinanceDao> baseDao = new HashMap<>();
    private OrganizationRef defaultManagedByOrganizationRef = null;

    @PostConstruct
    public void postConstruct() {
        loadBaseDataAccessObjects();
    }

    public void setDefaultManagedByOrganization() {

    }

    private void loadBaseDataAccessObjects() {
        baseDao.put(ERefDataCollectionNames.ACCOUNTING_CLASSIFICATION.displayText, this.accountingClassificationDao);
        baseDao.put(ERefDataCollectionNames.BILLED_SERVICE_CODE.displayText, this.billedServiceCodeDao);
        baseDao.put(ERefDataCollectionNames.BUDGET_LINE_ITEM.displayText, this.budgetLineItemDao);
        baseDao.put(ERefDataCollectionNames.COMMODITY_CODE.displayText, this.commodityCodeDao);
        baseDao.put(ERefDataCollectionNames.COST_CENTER.displayText, this.costCenterDao);
        baseDao.put(ERefDataCollectionNames.FINANCIAL_SYSTEM.displayText, this.financialSystemDao);
        baseDao.put(ERefDataCollectionNames.FOREIGN_CURRENCY.displayText, this.foreignCurrencyDao);
        baseDao.put(ERefDataCollectionNames.FUND_CODE.displayText, this.fundCodeDao);
        baseDao.put(ERefDataCollectionNames.FUND_USAGE_TYPE.displayText, this.fundUsageTypeDao);
        baseDao.put(ERefDataCollectionNames.MAIN_ACCOUNT_CODE.displayText, this.mainAccountCodeDao);
        baseDao.put(ERefDataCollectionNames.MAIN_ACCOUNT_TYPE.displayText, this.mainAccountTypeDao);
        baseDao.put(ERefDataCollectionNames.SALES_CODE_TYPE.displayText, this.salesCodeTypeDao);
        baseDao.put(ERefDataCollectionNames.SUB_ALLOCATION_HOLDER.displayText, this.subAllocationHolderDao);
        baseDao.put(ERefDataCollectionNames.SUB_CLASS.displayText, this.subClassDao);
        baseDao.put(ERefDataCollectionNames.TREASURY_DEPARTMENT.displayText, this.treasuryDepartmentDao);
        baseDao.put(ERefDataCollectionNames.MEMORANDUM_REASON.displayText, this.memorandumReasonDao);
        baseDao.put(ERefDataCollectionNames.MAIN_ACCOUNT_TEMPLATE.displayText, this.mainAccountTemplateDao);
        baseDao.put(ERefDataCollectionNames.FUND_IDENTIFICATION.displayText, this.fundIdentificationDao);
        baseDao.put(ERefDataCollectionNames.LINE_OF_ACCOUNTING_TEMPLATE.displayText, this.lineOfAccountingTemplateDao);
    }

    public RefDataList getRefDataListByCollectionName(String name) {
        return refDataListDao.getRefDataListByCollectionName(name);
    }

    public List<RefDataList> getRefDataListByModule(String module) {
        List<RefDataList> retList = refDataListDao.getRefDataListByModule(module);
        return retList;
    }

    public List<Object> getRefDataDetail(String collectionName, String fundingSourceSubType) {
        BaseFinanceDao baseFinanceDao = baseDao.get(collectionName);
        if (baseFinanceDao != null) {
            // TODO: Add fundingSourceSubTypes to all MainAccountCodes, for now just checking for OP
            if (fundingSourceSubType != null && EFundingSourceSubType.OTHER_PROCUREMENT.name().equals(fundingSourceSubType)) {
                return Arrays.asList(baseFinanceDao.findByFundingSourceSubType(fundingSourceSubType).toArray());
            }
            return Arrays.asList(baseFinanceDao.findAll().toArray());
        } else {
            throw new ApplicationException("Collection name " + collectionName + " not found");
        }
    }

    // TODO: should be able to refactor and "generalize"
    public Object createReferenceData(String collectionName, Object newReferenceData) {
        Object referenceData = null;
        BaseFinanceDao baseFinanceDao = baseDao.get(collectionName);

        if (ERefDataCollectionNames.ACCOUNTING_CLASSIFICATION.displayText.equals(collectionName)) {
            AccountingClassification accountingClassification = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", accountingClassification.code, collectionName);
            accountingClassification.managedByNodeRef = defaultManagedByOrganizationRef;
            referenceData = baseFinanceDao.createReferenceData(accountingClassification);

        } else if (ERefDataCollectionNames.BILLED_SERVICE_CODE.displayText.equals(collectionName)) {
            BilledServiceCode billedServiceCode = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", billedServiceCode.code, collectionName);
            billedServiceCode.managedByNodeRef = defaultManagedByOrganizationRef;
            referenceData = baseFinanceDao.createReferenceData(billedServiceCode);

        } else if (ERefDataCollectionNames.BUDGET_LINE_ITEM.displayText.equals(collectionName)) {
            BudgetLineItem budgetLineItem = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", budgetLineItem.code, collectionName);
            budgetLineItem.managedByNodeRef = defaultManagedByOrganizationRef;
            referenceData = baseFinanceDao.createReferenceData(budgetLineItem);

        } else if (ERefDataCollectionNames.COMMODITY_CODE.displayText.equals(collectionName)) {
            CommodityCode commodityCode = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", commodityCode.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(commodityCode);

        } else if (ERefDataCollectionNames.COST_CENTER.displayText.equals(collectionName)) {
            CostCenter costCenter = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", costCenter.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(costCenter);

        } else if (ERefDataCollectionNames.FINANCIAL_SYSTEM.displayText.equals(collectionName)) {
            FinancialSystem financialSystem = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("name", financialSystem.name, collectionName);
            referenceData = baseFinanceDao.createReferenceData(financialSystem);

        } else if (ERefDataCollectionNames.FOREIGN_CURRENCY.displayText.equals(collectionName)) {
            ForeignCurrency foreignCurrency = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", foreignCurrency.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(foreignCurrency);

        } else if (ERefDataCollectionNames.FUND_CODE.displayText.equals(collectionName)) {
            FundCode fundCode = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("name", fundCode.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(fundCode);

        } else if (ERefDataCollectionNames.FUND_USAGE_TYPE.displayText.equals(collectionName)) {
            FundUsageType fundUsageType = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("name", fundUsageType.name, collectionName);
            referenceData = baseFinanceDao.createReferenceData(fundUsageType);

        } else if (ERefDataCollectionNames.MAIN_ACCOUNT_CODE.displayText.equals(collectionName)) {
            MainAccountCode mainAccountCode = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", mainAccountCode.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(mainAccountCode);

        } else if (ERefDataCollectionNames.MAIN_ACCOUNT_TYPE.displayText.equals(collectionName)) {
            MainAccountType mainAccountType = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", mainAccountType.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(mainAccountType);
        } else if (ERefDataCollectionNames.MAIN_ACCOUNT_TEMPLATE.displayText.equals(collectionName)) {
            MainAccountTemplate mainAccountTemplate = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("mainAccountRef.code", mainAccountTemplate.mainAccountRef.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(mainAccountTemplate);
        } else if (ERefDataCollectionNames.SALES_CODE_TYPE.displayText.equals(collectionName)) {
            SalesCodeType salesCodeType = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", salesCodeType.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(salesCodeType);

        } else if (ERefDataCollectionNames.SUB_ALLOCATION_HOLDER.displayText.equals(collectionName)) {
            SubAllocationHolder subAllocationHolder = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", subAllocationHolder.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(subAllocationHolder);

        } else if (ERefDataCollectionNames.SUB_CLASS.displayText.equals(collectionName)) {
            SubClass subClass = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", subClass.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(subClass);

        } else if (ERefDataCollectionNames.TREASURY_DEPARTMENT.displayText.equals(collectionName)) {
            TreasuryDepartment treasuryDepartment = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", treasuryDepartment.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(treasuryDepartment);

        } else if (ERefDataCollectionNames.FUND_IDENTIFICATION.displayText.equals(collectionName)) {
            FundIdentification fundIdentification = convertReferenceObject(newReferenceData, baseFinanceDao);
            checkReferenceData("code", fundIdentification.code, collectionName);
            referenceData = baseFinanceDao.createReferenceData(fundIdentification);
        } else {
            throw new ApplicationException("PersistedEntity not found for " + collectionName);
        }
        return referenceData;
    }

    public Object getReferenceDataByField(String field, String value, String collectionName, boolean ignoreCase) {
        Object referenceData = null;

        BaseFinanceDao baseFinanceDao = baseDao.get(collectionName);
        if (baseFinanceDao != null) {
            referenceData = baseFinanceDao.findByField(field, value, ignoreCase);
        }
        return referenceData;
    }

    public Object getReferenceDataItemById(String id, String collectionName) {
        Object referenceData = null;

        BaseFinanceDao baseFinanceDao = baseDao.get(collectionName);
        if (baseFinanceDao != null) {
            referenceData = baseFinanceDao.findById(id);
        }
        return referenceData;
    }

    public Object updateReferenceData(String collectionName, Object referenceData) {
        BaseFinanceDao baseFinanceDao = baseDao.get(collectionName);
        PersistedEntity object = convertReferenceObject(referenceData, baseFinanceDao);
        return baseFinanceDao.update(object);
    }

    public boolean deleteReferenceData(String collectionName, String id) {
        BaseFinanceDao baseFinanceDao = baseDao.get(collectionName);
        baseFinanceDao.deleteById(id);
        return true;
    }

    private void checkReferenceData(String fieldName, String fieldValue, String collectionName) {
        Object foundReferenceData = getReferenceDataByField(fieldName, fieldValue, collectionName, false);
        if (foundReferenceData != null) {
            throw new ApplicationException(fieldValue + " already exists");
        }
    }

    public <T> T convertReferenceObject(Object referenceData, BaseFinanceDao baseFinanceDao) {
        ObjectMapper objectMapper = new ObjectMapper();
        return (T) objectMapper.convertValue(referenceData, baseFinanceDao.getClassType());
    }


    public void setDefaultManagedByOrgRef(OrganizationRef defaultManagedByOrgRef) {
        this.defaultManagedByOrganizationRef = defaultManagedByOrgRef;
    }

    public List<CommodityCode> getCommodityCodesByName(String financialSystemId, String commodityClassName) {
        return commodityCodeDao.getCommodityCodesByName(financialSystemId, commodityClassName);
    }

    public List<CommodityCode> getFullCommodityCodesBySystemAndUsage(String id, ECommodityCodeUsageType commodityUsageType) {
        return commodityCodeDao.getCommodityCodesBySystemAndUsage(id, commodityUsageType.getJsonValue());
    }

    public List<CommodityCodeRef> getCommodityCodesBySystemAndUsage(String financialSystemId, ECommodityCodeUsageType commodityUsageType) {
        List<CommodityCode> codes = commodityCodeDao.getCommodityCodesBySystemAndUsage(financialSystemId, commodityUsageType.getJsonValue());

        List<CommodityCodeRef> commodityCodeRefs;
        if (CollectionUtils.isNotEmpty(codes)) {
            commodityCodeRefs = new ArrayList<>();
            for (CommodityCode code : codes) {
                commodityCodeRefs.add(code.getRef());
            }
        }
        else {
            commodityCodeRefs = Collections.emptyList();
        }

        return commodityCodeRefs;
    }

    public CommodityCodeRef getCommodityCodeById(String commodityCodeId) {
        CommodityCodeRef codeRef = null;
        CommodityCode commodityCode = commodityCodeDao.findById(commodityCodeId);
        if (commodityCode != null) {
            codeRef = commodityCode.getRef();
        }

        return codeRef;
    }

    public List<CostCenterRef> getCostCentersFromTemplate(String financialSystemId,
                                                          String fundId, String fiscalYear, String acctClassCode) {

        List<LineOfAccountingTemplate> templates = lineOfAccountingTemplateDao.getCostCentersFromTemplate(financialSystemId,
                fundId, fiscalYear, acctClassCode);

        Set<CostCenterRef> set = new HashSet<>();
        for (LineOfAccountingTemplate temp: templates) {
            set.add(temp.costCenterRef);
        }
        return new ArrayList<>(set);
    }

    public List<AccountingClassificationRef> getAccountingClassificationsFromTemplate(String financialSystemId,
                                                                                     String fundIdentificationCode,
                                                                                     String fiscalYear) {

        List<LineOfAccountingTemplate> templates = lineOfAccountingTemplateDao.findAccountingClassification
                (financialSystemId, fundIdentificationCode, fiscalYear);

        Set<AccountingClassificationRef> set = new HashSet<>();
        for (LineOfAccountingTemplate temp: templates) {
            set.add(temp.accountingClassificationRef);
        }
        return new ArrayList<>(set);
    }

    public void updateOrganizationRefs(OrganizationRef organizationRef) {
        accountingClassificationDao.updateOrganizationRefs(organizationRef);
        billedServiceCodeDao.updateOrganizationRefs(organizationRef);
        budgetLineItemDao.updateOrganizationRefs(organizationRef);
        commodityCodeDao.updateOrganizationRefs(organizationRef);
        costCenterDao.updateOrganizationRefs(organizationRef);
        foreignCurrencyDao.updateOrganizationRefs(organizationRef);
        fundCodeDao.updateOrganizationRefs(organizationRef);
        fundIdentificationDao.updateOrganizationRefs(organizationRef);
        fundUsageTypeDao.updateOrganizationRefs(organizationRef);
        lineOfAccountingTemplateDao.updateOrganizationRefs(organizationRef);
        mainAccountCodeDao.updateOrganizationRefs(organizationRef);
        mainAccountTemplateDao.updateOrganizationRefs(organizationRef);
        mainAccountTypeDao.updateOrganizationRefs(organizationRef);
        salesCodeTypeDao.updateOrganizationRefs(organizationRef);
        subAllocationHolderDao.updateOrganizationRefs(organizationRef);
        subClassDao.updateOrganizationRefs(organizationRef);
        treasuryDepartmentDao.updateOrganizationRefs(organizationRef);
    }
}
