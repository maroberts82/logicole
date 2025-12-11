package logicole.servers.abi;


import logicole.apis.abi.IAbiCatalogMicroserviceApi;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.production.ABiCatalogManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.List;
import java.util.Map;


@ApplicationScoped
public class AbiCatalogMicroservice extends Microservice implements IAbiCatalogMicroserviceApi {
    @Inject
    private ABiCatalogManager abiCatalogManager;

    public AbiCatalogMicroservice() {
        super("ABi Catalog");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiCatalogManager;
    }

    @Override
    public int adjustEcriEquipmentCount(String ecriGuid, Integer adjustment) {
        return abiCatalogManager.adjustEcriEquipmentCount(ecriGuid, adjustment);
    }

    @Override
    public List<AbiCatalogRecord> findByEHRSearchCriteria(EhrSearchCriteria ehrSearchCriteria) {
        return abiCatalogManager.findByEHRSearchCriteria(ehrSearchCriteria);
    }

    @Override
    public List<String> syncEquipmentRecordCounts(Map<String, Integer> ecriProductCounts){
        return abiCatalogManager.syncEquipmentRecordCounts(ecriProductCounts);
    }

    @Override
    public AbiCatalogRecord getAbiCatalogRecordByEnterpriseProductIdentifier(String enterpriseProductIdentifier) {
        return abiCatalogManager.getAbiCatalogRecordByEnterpriseProductIdentifier(enterpriseProductIdentifier);
    }

    @Override
    public int updateAbiCatalogEnterpriseProductIdentifier(String oldEnterpriseProductIdentifier, String newEnterpriseProductIdentifier) {
        return  abiCatalogManager.updateAbiCatalogEnterpriseProductIdentifier(oldEnterpriseProductIdentifier, newEnterpriseProductIdentifier);
    }

    @Override
    public void updateCriticalItemCategoryRefs(CriticalItemCategoryRef ref) {
        abiCatalogManager.updateCriticalItemCategoryRefs(ref);
    }

    @Override
    public AbiCatalogRecord findByEcriGuid(String ecriGuid) {
        return abiCatalogManager.findByEcriGuid(ecriGuid);
    }
}
