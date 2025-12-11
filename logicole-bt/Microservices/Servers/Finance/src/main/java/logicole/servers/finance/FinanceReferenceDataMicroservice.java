package logicole.servers.finance;

import logicole.apis.finance.IFinanceReferenceDataMicroserviceApi;
import logicole.common.datamodels.finance.ECommodityCodeUsageType;
import logicole.common.datamodels.finance.RefDataList;
import logicole.common.datamodels.finance.referencedata.AccountingClassificationRef;
import logicole.common.datamodels.finance.referencedata.CommodityCode;
import logicole.common.datamodels.finance.referencedata.CommodityCodeRef;
import logicole.common.datamodels.finance.referencedata.CostCenterRef;
import logicole.common.datamodels.organization.OrganizationRef;
import logicole.common.general.exception.ApplicationException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.finance.business.FinanceReferenceDataManager;

import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class FinanceReferenceDataMicroservice extends Microservice implements IFinanceReferenceDataMicroserviceApi {

    @Inject
    FinanceReferenceDataManager financeReferenceDataManager;

    public FinanceReferenceDataMicroservice() {
        super("Finance Reference Data");
    }

    @Override
    public RefDataList getRefDataListByCollectionName(String name) {
        return financeReferenceDataManager.getRefDataListByCollectionName(name);
    }

    @Override
    public List<RefDataList> getRefDataListByModule(String module) {
        return financeReferenceDataManager.getRefDataListByModule(module);
    }

    @Override
    public void setDefaultManagedByOrgRef(OrganizationRef defaultManagedByOrgRef) {
        financeReferenceDataManager.setDefaultManagedByOrgRef(defaultManagedByOrgRef);
    }


    @Override
    public Object getReferenceDataItemById(String id, String collectionName) {
        return financeReferenceDataManager.getReferenceDataItemById(id, collectionName);
    }

    @Override
    public Object getReferenceDataByField(@QueryParam("field") String field,
                                          @QueryParam("value") String value,
                                          @QueryParam("collectionName") String collectionName,
                                          @QueryParam("ignoreCase") boolean ignoreCase) {
        return financeReferenceDataManager.getReferenceDataByField(field, value, collectionName, ignoreCase);
    }

    @Override
    public Object createReferenceData(@QueryParam("collectionName") String collectionName, Object referenceData) {
        return financeReferenceDataManager.createReferenceData(collectionName, referenceData);
    }

    @Override
    public Object updateReferenceData(@QueryParam("collectionName") String collectionName, Object referenceData) {
        return financeReferenceDataManager.updateReferenceData(collectionName, referenceData);
    }

    @Override
    public boolean deleteReferenceData(@QueryParam("collectionName") String collectionName, @QueryParam("id") String id) {
        return financeReferenceDataManager.deleteReferenceData(collectionName, id);
    }

    @Override
    public List<Object> getRefDataDetail(String collectionName, String fundingSourceSubType) {
        List<Object> rc = null;
        try {
            rc = financeReferenceDataManager.getRefDataDetail(collectionName, fundingSourceSubType);
        } catch (Exception e) {
            logger.error("Failed retrieving ref data", e);
            throw new ApplicationException("Failed retrieving ref data for collection " + collectionName + " Error Message: " + e.getMessage());
        }
        return rc;
    }

    @Override
    public List<CommodityCode> getCommodityCodesByName(String financialSystemId, String commodityClassName) {
        return financeReferenceDataManager.getCommodityCodesByName(financialSystemId, commodityClassName);
    }

    @Override
    public List<CommodityCode> getFullCommodityCodesBySystemAndUsage(String id, ECommodityCodeUsageType commodityUsageType) {
        return financeReferenceDataManager.getFullCommodityCodesBySystemAndUsage(id, commodityUsageType);
    }

    @Override
    public List<CommodityCodeRef> getCommodityCodesBySystemAndUsage(String financialSystemId, ECommodityCodeUsageType commodityUsageType) {
        return financeReferenceDataManager.getCommodityCodesBySystemAndUsage(financialSystemId, commodityUsageType);
    }

    @Override
    public CommodityCodeRef getCommodityCodeById(String commodityCodeId) {
        return financeReferenceDataManager.getCommodityCodeById(commodityCodeId);
    }

    @Override
    public List<CostCenterRef> getCostCentersFromTemplate(String financialSystemId, String fundId, String fiscalYear, String acctClassCode) {
        return financeReferenceDataManager.getCostCentersFromTemplate(financialSystemId, fundId, fiscalYear, acctClassCode);
    }

    @Override
    public List<AccountingClassificationRef> getAccountingClassificationsFromTemplate(String financialSystemId, String fundIdentificationCode, String fiscalYear) {
        return financeReferenceDataManager.getAccountingClassificationsFromTemplate(financialSystemId, fundIdentificationCode, fiscalYear);
    }
}
