package logicole.servers.equipment;


import logicole.apis.equipment.IEquipmentRecordMicroserviceApi;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.SiteEquipment;
import logicole.common.datamodels.abi.DmlssLink;
import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.datamodels.ehr.equipment.*;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.datamodels.equipment.record.*;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.servers.servers.Microservice;
import logicole.servers.equipment.business.EquipmentRecordManager;

import java.util.*;
import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;


@ApplicationScoped
public class EquipmentRecordMicroservice extends Microservice implements IEquipmentRecordMicroserviceApi {
    @Inject
    private EquipmentRecordManager equipmentRecordManager;


    public EquipmentRecordMicroservice() {
        super("Equipment Record");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = equipmentRecordManager;
    }

    @Override
    public DmlesSearchRequest buildEquipmentSearchRequest(SearchInputEquipmentRecord searchInputEquipmentRecord) {
        return equipmentRecordManager.buildEquipmentSearchRequest(searchInputEquipmentRecord);
    }

    @Override
    public EquipmentRecord getDmlssEquipmentRecord(String dodaac, int meId) {
        return equipmentRecordManager.getDmlssEquipmentRecord(dodaac, meId);
    }

    @Override
    public EquipRecordDashboardInfo getDmlssEquipRecordDashboardStats(List<String> siteDodaacs) {
        return equipmentRecordManager.getDmlssEquipRecordDashboardStats(siteDodaacs);
    }

    @Override
    public EhrEquipmentSynchronizationSearchResult searchDmlssEquipmentRecords(String siteOrgId, String customerOrgId,
                                                                               String enterpriseProductIdentifierFilter, String descriptionFilter,
                                                                               String manufacturerFilter, String modelNumberFilter) {
        return equipmentRecordManager.searchDmlssEquipmentRecords(siteOrgId, customerOrgId, enterpriseProductIdentifierFilter,
                descriptionFilter, manufacturerFilter, modelNumberFilter);
    }

    @Override
    public List<EquipmentRecord> getDmlssEquipmentByEntProdId(String enterpriseProductIdentifier) {
        return equipmentRecordManager.getDmlssEquipmentByEntProdId(enterpriseProductIdentifier);
    }

    @Override
    public EquipmentRecord findById(String id) {
        return equipmentRecordManager.findById(id);
    }

    @Override
    public List<EquipmentRecord> addRecords(List<EquipmentRecord> recordsToAdd) {
        return equipmentRecordManager.addRecords(recordsToAdd);
    }

    @Override
    public EquipmentRecord updateRecord(EquipmentRecord recordToUpdate) {
        return equipmentRecordManager.updateRecord(recordToUpdate);
    }

    @Override
    public List<EquipmentCatalogItem> getEquipmentCatalogItems(EhrSiteCustomer customer,
                                                               EEquipmentCatalogType type) {
        return equipmentRecordManager.getEquipmentCatalogItems(customer, type);
    }

    public List<EquipmentCatalogItem> getEquipmentMasterSupplyCatalogDelta(EhrSiteCustomer customer,
                                                                           EEquipmentCatalogType catType) {
        return equipmentRecordManager.getEquipmentMasterSupplyCatalogDelta(customer, catType);
    }

    @Override
    public AbiCountAdjustment processEquipmentRecordEvent(EquipmentRecordResponseWrapper wrapper) {
        return equipmentRecordManager.processEquipmentRecordEvent(wrapper);
    }

    @Override
    public Long getSiteEquipmentRecordByMeId(String siteDoDAAC, String meId) {
        return equipmentRecordManager.getSiteEquipmentRecordByMeId(siteDoDAAC, meId);
    }

    @Override
    public Long getSiteEquipmentRecordByItemId(String siteDoDAAC, String itemId) {
        return equipmentRecordManager.getSiteEquipmentRecordByItemId(siteDoDAAC, itemId);
    }

    @Override
    public Long getSiteEquipmentRecordAfterDate(String siteDoDAAC, Date modifiedDate) {
        return equipmentRecordManager.getSiteEquipmentRecordAfterDate(siteDoDAAC, modifiedDate);
    }

    @Override
    public Map<String, Integer>  syncEquipmentRecordCounts() {
        return equipmentRecordManager.syncEquipmentRecordCounts();
    }

    @Override
    public List<EquipmentRecord> getEquipmentRecordsForSiteCustomer(String siteId, String customerId) {
        return equipmentRecordManager.getEquipmentRecordsForSiteCustomer(siteId, customerId);
    }

    @Override
    public List<EquipmentRecord> getEhrEquipmentRecords(EhrSearchCriteria ehrSearchCriteria) {
        return equipmentRecordManager.getEhrEquipmentRecords(ehrSearchCriteria);
    }

    @Override
    public EquipmentRecord setEquipmentEhrEnabled(String id, boolean isEhrEnabled) {
        return equipmentRecordManager.setEquipmentEhrEnabled(id, isEhrEnabled);
    }

    @Override
    public List<SiteEquipment> getSiteEquipmentByEcriGuid(String ecriGuid) {
        return equipmentRecordManager.getSiteEquipmentByEcriGuid(ecriGuid);
    }

    @Override
    public void updateAbiCatalogRefs(ABiCatalogRecordRef aBiCatalogRecordRef) {
        equipmentRecordManager.updateAbiCatalogRefs(aBiCatalogRecordRef);
    }

    @Override
    public List<DmlssLink> getECRIEquipItems(String dodaac) {
        return equipmentRecordManager.getECRIEquipItems(dodaac);
    }

}

