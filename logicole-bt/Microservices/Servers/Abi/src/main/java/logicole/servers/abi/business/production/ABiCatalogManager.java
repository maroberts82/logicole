package logicole.servers.abi.business.production;

import logicole.common.datamodels.abi.BusinessRef;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.production.AbiCatalogDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@ApplicationScoped
public class ABiCatalogManager extends BaseManager {

    @Inject
    private AbiCatalogDao abiCatalogDao;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  abiCatalogDao;
    }

    public int adjustEcriEquipmentCount(String ecriGuid, Integer adjustment) {
        abiCatalogDao.incrementEquipmentCount(ecriGuid, adjustment);
        return adjustment;
    }

    public List<String> syncEquipmentRecordCounts(Map<String, Integer> ecriProductCounts) {
        List<String> results = new ArrayList<>();

        List<AbiCatalogRecord> abiRecords = abiCatalogDao.getEcriEquipmentRecordCounts();

        for (AbiCatalogRecord abiRecord : abiRecords) {
            String key = abiRecord.ecriGuid;
            Integer abiIntegerCount = abiRecord.equipmentCount;
            int abiCount = abiIntegerCount == null ? 0 : abiIntegerCount;

            int equipmentCount = 0;
            if (ecriProductCounts.containsKey(key)) {
                equipmentCount = ecriProductCounts.get(key);
            }

            if (abiCount != equipmentCount) {
                results.add(String.format("Updated catalog record for Ecri Guid %s from %d to %d", abiRecord.getId(), abiCount, equipmentCount));
                abiCatalogDao.setEquipmentCount(key,equipmentCount);
            }
        }

        return results;
    }

    public List<AbiCatalogRecord> findByEHRSearchCriteria(EhrSearchCriteria ehrSearchCriteria) {
        return abiCatalogDao.findByEHRSearchCriteria(ehrSearchCriteria);
    }

    public AbiCatalogRecord getAbiCatalogRecordByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return abiCatalogDao.findByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    public int updateAbiCatalogEnterpriseProductIdentifier(String oldEnterpriseProductIdentifier, String newEnterpriseProductIdentifier) {
       return  abiCatalogDao.updateAbiCatalogEnterpriseProductIdentifier(oldEnterpriseProductIdentifier, newEnterpriseProductIdentifier);

    }

    public void updateCriticalItemCategoryRefs(CriticalItemCategoryRef ref) {
        abiCatalogDao.updateCriticalItemCategoryRefs(ref);
    }

    public AbiCatalogRecord findByEcriGuid(String ecriGuid) {
        return abiCatalogDao.findByEcriGuid(ecriGuid);
    }

    public List<String> getDistinctManufacturerNames() {
        return abiCatalogDao.getDistinctManufacturerNames();
    }

    public void populateBusinessRefsForManufacturer(String manufacturer, BusinessRef businessRef) {
        abiCatalogDao.populateBusinessRefsForManufacturer(manufacturer, businessRef);
    }

}
