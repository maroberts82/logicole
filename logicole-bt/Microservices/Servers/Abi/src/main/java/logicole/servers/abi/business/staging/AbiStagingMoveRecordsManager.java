package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.AbiCatalogBase;
import logicole.common.datamodels.abi.staging.ABiCatalogRecordUpdate;
import logicole.common.datamodels.abi.staging.AbiCatalogRecord;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.ChangedField;
import logicole.common.datamodels.abi.staging.MoveRecordsResponse;
import logicole.common.general.util.ObjectMapper;
import logicole.common.servers.business.BaseManager;
import logicole.common.servers.persistence.UpdateInformation;
import logicole.servers.abi.dao.staging.AbiCatalogRecordDao;
import logicole.servers.abi.dao.staging.AbiCatalogStagingDao;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.*;
import java.util.stream.Collectors;

@ApplicationScoped
public class AbiStagingMoveRecordsManager extends BaseManager {
    @Inject
    private AbiCatalogStagingDao abiCatalogStagingDao;
    @Inject
    private FindRecordManager findRecordManager;
    @Inject
    private AbiCatalogRecordDao abiCatalogRecordDao;
    @Inject
    private ObjectMapper objectMapper;

    @PostConstruct
    public void setBaseDao() {
        baseMongoDao = abiCatalogRecordDao;
    }

    public ABiCatalogRecordUpdate publishRecordToProduction(AbiCatalogStaging recordWithUpdates) {
        return addOrUpdateProductionRecord(recordWithUpdates);
    }

    ABiCatalogRecordUpdate addOrUpdateProductionRecord(AbiCatalogStaging recordWithUpdates) {
        ABiCatalogRecordUpdate aBiCatalogRecordUpdate = null;
        this.logger.info("addOrUpdateProductionRecord: starting.");
        List<AbiCatalogStaging> childRecords = abiCatalogStagingDao.getMergedChildren(recordWithUpdates.getId());
        Set<String> epiSet = childRecords.stream().map(r -> r.enterpriseProductIdentifier).collect(Collectors.toSet());
        boolean isMergedRecord = childRecords.size() > 0;

        this.logger.info("removeChildRecordsFromProduction: Number of Merged Children: " + childRecords.size());
        if (isMergedRecord) {
            aBiCatalogRecordUpdate = handleMergedRecord(recordWithUpdates, childRecords, epiSet);
        } else {
            aBiCatalogRecordUpdate = handleNonMergedRecord(recordWithUpdates, epiSet);}
        return aBiCatalogRecordUpdate;
    }

    private ABiCatalogRecordUpdate handleMergedRecord(AbiCatalogStaging recordWithUpdates,
                                                      List<AbiCatalogStaging> childRecords, Set<String> epiSet) {
        ABiCatalogRecordUpdate aBiCatalogRecordUpdate = null;
        if (Objects.isNull(recordWithUpdates)) {
            return null;
        }

        boolean isInsert = true;
        Set<String> recordIdsToDelete = new HashSet<String>();

        AbiCatalogRecord productionRecord = null;
        Set<AbiCatalogRecord> productionRecords = findRecordManager.findExistingProductionRecords(recordWithUpdates);
        if (productionRecords == null || productionRecords.isEmpty()) {
            isInsert = true;
        } else {
            for (AbiCatalogRecord currentProductionRecord: productionRecords) {
                if(recordWithUpdates.getId() != null ) {
                    if (recordWithUpdates.getId().equals(currentProductionRecord.getId())) {
                        isInsert = false;
                        productionRecord = currentProductionRecord;
                    } else {
                        this.logger.info("abiCatalogRecordDao.delete  1:"+ currentProductionRecord.getId());
                        abiCatalogRecordDao.deleteById(currentProductionRecord.getId());
                    }
                }
            }
        }

        for (AbiCatalogStaging childRecord : childRecords) {
            this.logger.info("removeChildRecordsFromProduction: looking for child record EntProdId: {}, NDC: {}, catSource: {}",
                    childRecord.enterpriseProductIdentifier, childRecord.ndc, childRecord.catalogSource);

            Set<AbiCatalogRecord> childProductionRecords = findRecordManager.findExistingProductionRecords(childRecord);
            if (childProductionRecords != null) {
                recordIdsToDelete.addAll(childProductionRecords.stream().map(r -> r.getId()).collect(Collectors.toSet()));
            }
        }

        if (recordWithUpdates != null) {
            recordIdsToDelete.remove(recordWithUpdates.getId());
        }

        for (String id: recordIdsToDelete) {
            this.logger.info("removeChildRecordsFromProduction: found child record by id and deleting it.");
            this.logger.info("abiCatalogRecordDao.delete  2:"+ id);
            abiCatalogRecordDao.deleteById(id);
        }

        if (isInsert == true) {
            aBiCatalogRecordUpdate = insertCatalogRecord(recordWithUpdates, epiSet);
        } else {
            aBiCatalogRecordUpdate = updateCatalogRecord(recordWithUpdates, productionRecord, epiSet);
        }

        return aBiCatalogRecordUpdate;
    }

    private ABiCatalogRecordUpdate handleNonMergedRecord(AbiCatalogStaging recordWithUpdates, Set<String> epiSet) {
        ABiCatalogRecordUpdate aBiCatalogRecordUpdate = null;
        AbiCatalogRecord productionRecord = null;
        Set<AbiCatalogRecord> productionRecords = findRecordManager.findExistingProductionRecords(recordWithUpdates);
        boolean isInsert = true;

        if (productionRecords == null || productionRecords.isEmpty()) {
            isInsert = true;
        } else {
            for (AbiCatalogRecord currentProductionRecord: productionRecords) {
                if(recordWithUpdates.getId() != null ) {
                    if (recordWithUpdates.getId().equals(currentProductionRecord.getId())) {
                        isInsert = false;
                        productionRecord = currentProductionRecord;
                    } else {
                        this.logger.info("abiCatalogRecordDao.delete  3 :"+ currentProductionRecord.getId());
                        abiCatalogRecordDao.deleteById(currentProductionRecord.getId());
                    }
                }
            }
        }
        if (isInsert == true) {
            aBiCatalogRecordUpdate = insertCatalogRecord(recordWithUpdates, epiSet);
        } else {
            aBiCatalogRecordUpdate = updateCatalogRecord(recordWithUpdates, productionRecord, epiSet);
        }
        return aBiCatalogRecordUpdate;
    }

    private ABiCatalogRecordUpdate insertCatalogRecord(AbiCatalogStaging recordWithUpdates, Set<String> epiSet){
        this.logger.info("addOrUpdateProductionRecord: record does not already exist in production.");
        AbiCatalogRecord productionRecord = objectMapper.getObject(AbiCatalogRecord.class, recordWithUpdates);

        this.logger.info("addOrUpdateProductionRecord: clearing workflow fields, setting pub date, INSERTING NEW prod record.");
        clearWorkflowFieldsAndSetPublishedDate(productionRecord);
        abiCatalogRecordDao.insert(productionRecord, false);

        ABiCatalogRecordUpdate aBiCatalogRecordUpdate = new ABiCatalogRecordUpdate();
        aBiCatalogRecordUpdate.abiCatalogRecord = this.objectMapper.getObject(AbiCatalogRecord.class,
                recordWithUpdates);
        aBiCatalogRecordUpdate.syncProduct = true;
        aBiCatalogRecordUpdate.epiSet = epiSet;
        return aBiCatalogRecordUpdate;
    }

    private ABiCatalogRecordUpdate updateCatalogRecord(AbiCatalogStaging recordWithUpdates, AbiCatalogRecord productionRecord, Set<String> epiSet){
        if (!productionRecord.enterpriseProductIdentifier.equals(recordWithUpdates.enterpriseProductIdentifier)) {
            epiSet.add(productionRecord.enterpriseProductIdentifier);
        }

        this.logger.info("addOrUpdateProductionRecord: record exists in production.");
        this.logger.info("addOrUpdateProductionRecord: clearing workflow fields, setting pub date, UPDATING EXISTING prod record.");
        clearWorkflowFieldsAndSetPublishedDate(recordWithUpdates);
        UpdateInformation<AbiCatalogRecord> updateInformation = updateRecord(productionRecord, recordWithUpdates);

        // if these are the only fields modified, then there is no need to publish this record for product sync.
        List<String> fieldsToIgnore = Arrays.asList("approvedBy", "approvalNote", "updatedDate",
                "recordStatus", "logger", "id", "_metadata", "publishedDate", "siteCount" );

        List<String> result = new ArrayList();
        for (ChangedField changedField : updateInformation.changedFields){
            result.add(changedField.fieldName);
        }
        result.removeAll(new HashSet<>(fieldsToIgnore));
        ABiCatalogRecordUpdate aBiCatalogRecordUpdate = new ABiCatalogRecordUpdate();
        if (result.size() > 0 ){
            aBiCatalogRecordUpdate.abiCatalogRecord = this.objectMapper.getObject(AbiCatalogRecord.class,
                    recordWithUpdates);
            aBiCatalogRecordUpdate.epiSet = epiSet;
            aBiCatalogRecordUpdate.syncProduct = true;
        }
        return aBiCatalogRecordUpdate;
    }

    private void clearWorkflowFieldsAndSetPublishedDate(AbiCatalogBase recordWithUpdates) {
        recordWithUpdates.approvalNote = null;
        recordWithUpdates.updatedDate = null;
        recordWithUpdates.recordStatus = null;
        recordWithUpdates.publishedDate = new Date();
    }


    protected UpdateInformation<AbiCatalogRecord> updateRecord(AbiCatalogRecord sourceRecordDO, AbiCatalogBase recordWithUpdatesDO) {
        List<String> fieldsToIgnore = Arrays.asList("approvedBy", "approvalNote", "updatedDate",
                "recordStatus", "logger", "id", "_metadata");
        return abiCatalogRecordDao.updateRecord(sourceRecordDO, recordWithUpdatesDO, fieldsToIgnore);
    }

    public MoveRecordsResponse applyStagingRecordChangesToProduction(List<String> idList) {
        this.logger.info("applyStagingRecordChangesToProduction: starting. Number of records to add or update: " + idList.size());
        MoveRecordsResponse response = new MoveRecordsResponse();
        idList.forEach(id -> {
            AbiCatalogStaging record = abiCatalogStagingDao.findById(id);
            if (record != null) {
                ABiCatalogRecordUpdate updatedRecord = addOrUpdateProductionRecord(record);
                response.aBiCatalogRecordUpdate.add(updatedRecord);
                response.idsThatWereMoved.add(id);
            } else {
                response.idsThatWereNotMoved.add(id);
            }
        });
        this.logger.info("applyStagingRecordChangesToProduction: completed.");
        return response;
    }

    public MoveRecordsResponse moveApprovedStagingRecordsToProduction() {
        MoveRecordsResponse response = new MoveRecordsResponse();
        this.logger.info("moveStagingRecordsToProduction: starting.");
        List<AbiCatalogStaging> approvedStagingRecords =
                abiCatalogStagingDao.searchRecords("APPROVED", "CONTAINS", "");
        this.logger.info("moveStagingRecordsToProduction: Number of records to add or update: " + approvedStagingRecords.size());
        approvedStagingRecords.forEach(record -> {
            ABiCatalogRecordUpdate updatedRecord = publishRecordToProduction(record);
            response.aBiCatalogRecordUpdate.add(updatedRecord);
            response.idsThatWereMoved.add(record.getId());
        });
        return response;
    }
}
