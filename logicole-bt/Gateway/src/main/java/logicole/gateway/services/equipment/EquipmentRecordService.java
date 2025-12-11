package logicole.gateway.services.equipment;

import logicole.apis.equipment.IEquipmentRecordMicroserviceApi;
import logicole.common.datamodels.abi.ABiCatalogRecordRef;
import logicole.common.datamodels.abi.SiteEquipment;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.abi.DmlssLink;
import logicole.common.datamodels.dmlss.EhrSiteCustomer;
import logicole.common.datamodels.search.DmlesSearchResponse;
import logicole.gateway.services.abi.AbiCatalogService;
import logicole.gateway.services.abi.AbiStagingService;
import logicole.gateway.services.communications.DmlssCommunicationsService;
import logicole.gateway.services.dmlss.EquipmentRecordPullServerRequest;
import logicole.common.datamodels.ehr.equipment.*;
import logicole.common.datamodels.ehr.product.EhrSearchCriteria;
import logicole.common.datamodels.ehr.equipment.EhrEquipmentSynchronizationSearchResult;
import logicole.common.datamodels.equipment.record.*;
import logicole.common.datamodels.search.request.DmlesSearchRequest;
import logicole.common.datamodels.user.CurrentUser;
import logicole.common.general.exception.ApplicationException;
import logicole.common.general.jms.JmsClient;
import logicole.common.general.util.JSONUtil;
import logicole.gateway.common.BaseGatewayService;
import logicole.gateway.services.ehr.EhrSearchUtil;
import logicole.gateway.services.organization.OrganizationService;
import logicole.gateway.services.search.SearchService;

import java.io.IOException;
import java.util.*;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;

@ApplicationScoped
public class EquipmentRecordService extends BaseGatewayService<IEquipmentRecordMicroserviceApi> {

    @Inject
    AbiCatalogService abiCatalogService;

    @Inject
    AbiStagingService abiStagingService;

    @Inject
    DmlssCommunicationsService dmlssCommunicationsService;

    @Inject
    OrganizationService organizationService;

    @Inject
    SearchService searchService;

    @Inject
    JmsClient jmsClient;

    @Inject
    JSONUtil jsonUtil;


    public EquipmentRecordService() {
        super("EquipmentRecord");
    }

    public CurrentUser getCurrentUser() {
        return currentUserBT.getCurrentUser();
    }

    public String getDmlssEquipmentRecordESResults(SearchInputEquipmentRecord searchInputEquipmentRecord) throws IOException, ApplicationException {
        CurrentUser currentUser = currentUserBT.getCurrentUser();
        List<String> orgIds = organizationService.getOrganizationOrgIdsForParent(currentUser.profile.currentNodeRef.getId());
        searchInputEquipmentRecord.orgIds = orgIds;
        DmlesSearchRequest searchRequest = microservice.buildEquipmentSearchRequest(searchInputEquipmentRecord);
        return searchService.getSearchResults(searchRequest);
    }

    public EquipmentRecord getDmlssEquipmentRecord(String dodaac, int meId) {
        return microservice.getDmlssEquipmentRecord(dodaac, meId);
    }

    public EquipRecordDashboardInfo getDmlssEquipRecordDashboardStats() {
        CurrentUser currentUser = currentUserBT.getCurrentUser();
        String nodeId = currentUser.profile.currentNodeRef.id;
        List<String> orgIdentifiers = organizationService.getAllOrganizationIdentifiersAtOrBelow(nodeId);
        return microservice.getDmlssEquipRecordDashboardStats(orgIdentifiers);
    }

    public EhrEquipmentSynchronizationSearchResult searchDmlssEquipmentRecords(String siteOrgId, String customerOrgId,
                                                                               String enterpriseProductIdentifierFilter, String descriptionFilter,
                                                                               String manufacturerFilter, String modelNumberFilter) {
        return microservice.searchDmlssEquipmentRecords(siteOrgId, customerOrgId, enterpriseProductIdentifierFilter,
                descriptionFilter, manufacturerFilter, modelNumberFilter);
    }

    public List<EquipmentRecord> getDmlssEquipmentByEntProdId(String enterpriseProductIdentifier) {
        return microservice.getDmlssEquipmentByEntProdId(enterpriseProductIdentifier);
    }

    public EquipmentRecord findById(String id) {
        return microservice.findById(id);
    }

    public List<EquipmentRecord> addRecords(List<EquipmentRecord> recordsToAdd) {
        for (EquipmentRecord equipmentRecord : recordsToAdd) {
            AbiCatalogRecord abiCatalogRecord = abiCatalogService.getAbiCatalogRecordByEnterpriseProductIdentifier(equipmentRecord.enterpriseProductIdentifier);
            if (abiCatalogRecord != null) {
                equipmentRecord.abiCatalogRecordRef = abiCatalogRecord.getRef();
            } else {
                equipmentRecord.abiCatalogRecordRef = null;
            }
        }
        return microservice.addRecords(recordsToAdd);
    }

    public EquipmentRecord updateRecord(EquipmentRecord recordToUpdate) {
        AbiCatalogRecord abiCatalogRecord = abiCatalogService.getAbiCatalogRecordByEnterpriseProductIdentifier(recordToUpdate.enterpriseProductIdentifier);
        if (abiCatalogRecord != null) {
            recordToUpdate.abiCatalogRecordRef = abiCatalogRecord.getRef();
        } else {
            recordToUpdate.abiCatalogRecordRef = null;
        }
        return microservice.updateRecord(recordToUpdate);
    }

    public List<EquipmentCatalogItem> getEquipmentCatalogItemsComplete(EhrSiteCustomer customer) {
        return  microservice.getEquipmentCatalogItems(customer,
                EEquipmentCatalogType.EQUIPMENT_COMPLETE);
    }

    public List<EquipmentCatalogItem> getEquipmentCatalogItemsDelta(EhrSiteCustomer customer) {
        return microservice.getEquipmentMasterSupplyCatalogDelta(customer,
                EEquipmentCatalogType.EQUIPMENT_DELTA);
    }

    public void processEquipmentRecordMessage(EquipmentRecord record) {
        EquipmentRecordResponseWrapper wrapper = new EquipmentRecordResponseWrapper();
        wrapper.record = record;

        AbiCatalogRecord abiCatalogRecord = abiCatalogService.findByEcriGuid(record.ecriProductId);
        if (abiCatalogRecord != null) {
            record.enterpriseProductIdentifier = abiCatalogRecord.enterpriseProductIdentifier;
            record.abiCatalogRecordRef = abiCatalogRecord.getRef();
        }
        AbiCountAdjustment response = microservice.processEquipmentRecordEvent(wrapper);

        for (Map.Entry<String, Integer> entry: response.getItems()) {
            String ecriGuid = entry.getKey();
            Integer adjustment = entry.getValue();
            this.logger.debug("Guid - {} " + ecriGuid + " adjustment - {} " + adjustment);
            abiStagingService.adjustEcriEquipmentCount(ecriGuid, adjustment);
            abiCatalogService.adjustEcriEquipmentCount(ecriGuid, adjustment);
        }
    }

    public List<EquipmentRecord> getEquipmentRecordsForSiteCustomer(String siteId, String customerId) {
        return microservice.getEquipmentRecordsForSiteCustomer(siteId, customerId);
    }

    public Long getSiteEquipmentRecordByMeId(String siteDoDAAC, String meId) {
        return microservice.getSiteEquipmentRecordByMeId(siteDoDAAC, meId);
    }

    public Long getSiteEquipmentRecordByItemId(String siteDoDAAC, String itemId) {
        return microservice.getSiteEquipmentRecordByItemId(siteDoDAAC, itemId);
    }

    public Long getSiteEquipmentRecordAfterDate(String siteDoDAAC, Date modifiedDate) {
        return microservice.getSiteEquipmentRecordAfterDate(siteDoDAAC, modifiedDate);
    }

    public String processUploadedEquipmentRecordFile(byte[] fileContent, String uploadedFileName)  throws ApplicationException {
        List<String> jsonDocuments = new ArrayList<>();
        try {
            jsonDocuments = jsonUtil.splitJson(fileContent);
            for (String jsonDocument : jsonDocuments) {
                jmsClient.sendTextMessageToQueue(jsonDocument, "EquipmentRecord_Response", JmsClient.BUSINESS_EVENT, null);
            }

        } catch (Exception ioe) {
            throw new ApplicationException("Was not able to upload Equipment Record File");
        }
        return "FileManager was successfully uploaded";
    }

    public List<String> syncEquipmentRecordCounts() {
        List<String> results = new ArrayList<>();
        Map<String, Integer> ecriProductCounts =  microservice.syncEquipmentRecordCounts();
        results.addAll(abiCatalogService.syncEquipmentRecordCounts(ecriProductCounts));
        results.addAll(abiStagingService.syncEquipmentRecordCounts(ecriProductCounts));
       return results;
    }

    public List<EquipmentRecord> getEhrEquipmentRecords(EhrSearchCriteria ehrSearchCriteria) throws IOException, ApplicationException {
        SearchInputEquipmentRecord searchInputEquipmentRecord = new SearchInputEquipmentRecord();
        searchInputEquipmentRecord.queryString = EhrSearchUtil.buildEhrSearchString(ehrSearchCriteria);
        searchInputEquipmentRecord.filters = EhrSearchUtil.buildEhrEquipmentFilters(ehrSearchCriteria);
        searchInputEquipmentRecord.searchFields = EhrSearchUtil.buildEquipmentSearchFields(ehrSearchCriteria);
        DmlesSearchRequest searchRequest = microservice.buildEquipmentSearchRequest(searchInputEquipmentRecord);
        DmlesSearchResponse searchResponse = searchService.getSearchResponse(searchRequest);
        String resultsString = jsonUtil.serialize(searchResponse.hits.fields);
        List<EquipmentRecord> records = jsonUtil.deserializeList(resultsString, EquipmentRecord[].class);
        return records;
    }

    public EquipmentRecord setEquipmentEhrEnabled(String id, boolean isEhrEnabled) {
        return microservice.setEquipmentEhrEnabled(id, isEhrEnabled);
    }

    // For testing purposes only
    public EquipmentRecord deserializeEquipmentRecord(EquipmentRecord equipmentRecordMessage) throws IOException {
        String messageText = equipmentRecordMessage.toString();
        EquipmentRecord equipRecOut = jsonUtil.deserialize(messageText, EquipmentRecord.class);
        return equipRecOut;
    }

    public List<SiteEquipment> getSiteEquipmentByEcriGuid(String ecriGuid) {
        return microservice.getSiteEquipmentByEcriGuid(ecriGuid);
    }

    public List<EquipmentRecord> loadDmlssEquipmentRecordData(EquipmentRecordPullServerRequest equipmentRecordPullServerRequest) {
        logger.info("DER - Starting pull from DMLSS database {} starting with {}", equipmentRecordPullServerRequest.serverTransaction.dmlssServerRef.dodaac, equipmentRecordPullServerRequest.startingEquipmentRecordDate);
        List<EquipmentRecord> records = dmlssCommunicationsService.getDmlssEquipmentRecords(equipmentRecordPullServerRequest);
        logger.info("DER - Starting processing of {} records", records.size());
        records.forEach(this::processEquipmentRecordMessage);
        logger.info("DER - loadDmlssEquipmentRecordData processed " + records.size() + " records for  " + equipmentRecordPullServerRequest.serverTransaction.dmlssServerRef.dodaac);
        return records;
    }

    public void updateAbiCatalogRefs(ABiCatalogRecordRef aBiCatalogRecordRef) {
        microservice.updateAbiCatalogRefs(aBiCatalogRecordRef);
    }

    public List<DmlssLink> getECRIEquipItems(String dodaac){
        return microservice.getECRIEquipItems(dodaac);
    }


}
