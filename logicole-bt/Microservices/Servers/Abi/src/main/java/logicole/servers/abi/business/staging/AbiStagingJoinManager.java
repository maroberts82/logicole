package logicole.servers.abi.business.staging;

import logicole.common.datamodels.abi.staging.ABiCatalogStagingRecordSummary;
import logicole.common.datamodels.abi.staging.ABiManagerBuilder;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.MmcProductIdentifierMapRecord;
import logicole.common.datamodels.abi.staging.join.InitiateJoinSettings;
import logicole.common.datamodels.abi.staging.join.JoinRecordCommand;
import logicole.common.datamodels.abi.staging.join.JoinStagingRecordsState;
import logicole.common.datamodels.abi.staging.join.StagingRecordByMmc;
import logicole.common.datamodels.abi.types.CatalogSourceType;
import logicole.common.general.util.ObjectMapper;
import logicole.common.general.util.string.StringUtil;
import logicole.common.servers.business.BaseManager;
import logicole.servers.abi.dao.staging.AbiStagingJoinDao;
import logicole.servers.abi.dao.staging.MmcProductIdentifierMapDao;
import org.bson.Document;
import org.bson.types.ObjectId;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;

@ApplicationScoped
public class AbiStagingJoinManager extends BaseManager {

    @Inject
    private AbiStagingJoinDao abiStagingJoinDao;
    @Inject
    private ApprovalManager approvalManager;
    @Inject
    private MmcProductIdentifierMapDao mmcProductIdentifierMapDao;
    @Inject
    private ObjectMapper objectMapper;

    @PostConstruct
    public void setBaseDao(){
        baseMongoDao =  abiStagingJoinDao;
    }

    public JoinStagingRecordsState initiateJoinRecordProcess(InitiateJoinSettings settings) {

        JoinStagingRecordsState state = new JoinStagingRecordsState();
        for (int i = 0; i < settings.recordIdsToJoin.size(); i++) {
            String currentId = settings.recordIdsToJoin.get(i);
            AbiCatalogStaging fullRecord = abiStagingJoinDao.findById(currentId);
            if (currentId.equals(settings.preferredRecordId)) {
                state.preferredRecordIndex = i;
                state.masterRecord = fullRecord;
            }
            state.joinCandidates.add(fullRecord);

        }
        state.masterRecord.siteCount = sumSiteCounts(state.joinCandidates);
        state.masterRecord.equipmentCount = sumEquipmentCounts(state.joinCandidates);

        return state;
    }

    private Integer sumSiteCounts(List<AbiCatalogStaging> joinCandidates) {
        int siteCountTotal = 0;
        for (AbiCatalogStaging record : joinCandidates) {
            if ((record != null) && (record.siteCount != null)) {
                siteCountTotal += record.siteCount;
            }
        }
        return siteCountTotal;
    }

    private Integer sumEquipmentCounts(List<AbiCatalogStaging> joinCandidates) {
        int equipmentCountTotal = 0;
        for (AbiCatalogStaging record : joinCandidates) {
            if ((record != null) && (record.equipmentCount != null)) {
                equipmentCountTotal += record.equipmentCount;
            }
        }
        return equipmentCountTotal;
    }

    public AbiCatalogStaging getMasterRecord(JoinRecordCommand joinRecordCommand) {
        AbiCatalogStaging existingMasterRecord = null;
        if (!StringUtil.isEmptyOrNull(joinRecordCommand.masterRecord.getId())) {
            existingMasterRecord = abiStagingJoinDao.findById(joinRecordCommand.masterRecord.getId());
        } else {
            existingMasterRecord = abiStagingJoinDao.findMasterByMmcIdList(joinRecordCommand.masterRecord.mmcProductIdentifiers);
        }
        return existingMasterRecord;
    }

    public AbiCatalogStaging processSaveJoinRecordCommand(ABiManagerBuilder aBiManagerBuilder) {
        aBiManagerBuilder.recordToUpdate.catalogSource = CatalogSourceType.MERGING;
        return saveMasterRecord(aBiManagerBuilder);
    }

    public AbiCatalogStaging saveMasterRecord(ABiManagerBuilder aBiManagerBuilder) {
        AbiCatalogStaging result = null;

        if (aBiManagerBuilder.existingRecord == null) {
            approvalManager.prependApprovalNote(aBiManagerBuilder.recordToUpdate, "Created Merged Record.");

            aBiManagerBuilder.recordToUpdate = abiStagingJoinDao.insert(aBiManagerBuilder.recordToUpdate);
            result = aBiManagerBuilder.recordToUpdate;
        } else {
            List<String> fieldsToIgnore = Arrays.asList("logger", "_id");
            Integer numRecordsUpdated = abiStagingJoinDao.updateMasterRecord(aBiManagerBuilder.existingRecord, aBiManagerBuilder.recordToUpdate, fieldsToIgnore);
            this.logger.debug("*** Saved Master Record. Num Records Changed: " + numRecordsUpdated);
            result = aBiManagerBuilder.existingRecord;
        }

        return result;
    }

    public boolean doesOldMmcProductIdentifierExist(Integer childMmcId) {
        return mmcProductIdentifierMapDao.doesOldMmcProductIdentifierExist(childMmcId);
    }

    public void insertNewMmcProductList(List<MmcProductIdentifierMapRecord> recordList) {
        for (MmcProductIdentifierMapRecord record : recordList) {
            mmcProductIdentifierMapDao.insert(record);
        }
    }

    public Integer setMergedToField(String childId, String masterRecordId) {
        return abiStagingJoinDao.setMergedToField(childId, masterRecordId);
    }

    public void deleteMergeInitiatedRecord(String masterRecordId) {
        abiStagingJoinDao.deleteMergeInitiatedRecord(masterRecordId);
    }

    public List<StagingRecordByMmc> getMergePossibilitiesByMmc() {
        Iterator<Document> rows = abiStagingJoinDao.getMergePossibilitiesByMmc();
        List<StagingRecordByMmc> stagingRecords = new ArrayList<>();
        while (rows.hasNext()) {
            Document row = rows.next();
            logger.debug("getMergePossibilitiesByMmc. Building staging record for row.");
            StagingRecordByMmc stagingRecord = buildStagingRecord(objectMapper, row);
            stagingRecords.add(stagingRecord);
        }
        stagingRecords.sort((o1, o2) -> o1.mmcId.compareTo(o2.mmcId));
        logger.debug("getMergePossibilitiesByMmc returning " + stagingRecords.size() + " records");
        return stagingRecords;
    }

    private StagingRecordByMmc buildStagingRecord(ObjectMapper objectMapper, Document row) {
        StagingRecordByMmc stagingRecord = new StagingRecordByMmc();
                Document id = row.get("_id", Document.class);
        Object mmcIdObject = id.get("mmcProductIdentifier");
        Integer count = row.get("count", Integer.class);
        logger.debug("Building Staging Record for mmcID " + mmcIdObject.toString() + " which has " + count + " associated records");

        stagingRecord.count = count;
        stagingRecord.mmcId = mmcIdObject.toString();

        List<Document> idList = row.get("record", ArrayList.class);
        Iterator<Document> listItems = idList.iterator();
        while (listItems.hasNext()) {
            Document listItem = listItems.next();
            ObjectId recordId = listItem.get("_id", ObjectId.class);

            AbiCatalogStaging rec = abiStagingJoinDao.findById(recordId.toString());
            logger.debug("Calling Object Mapper");

            AbiCatalogStaging fullRecord = objectMapper.getObject(AbiCatalogStaging.class, rec);
            ABiCatalogStagingRecordSummary summaryRecord = new ABiCatalogStagingRecordSummary(fullRecord);
            logger.debug("Adding to staging record list.");
            stagingRecord.stagingRecords.add(summaryRecord);
        }
        logger.debug("buildStagingRecord is complete.");

        return stagingRecord;
    }

    public List<AbiCatalogStaging> getMergedRecordList(String filterData) {
        return abiStagingJoinDao.getMergedRecordList(filterData);
    }

    public List<AbiCatalogStaging> undoMerge(String masterRecordId) {

        AbiCatalogStaging masterRecord = abiStagingJoinDao.findById(masterRecordId);
        List<AbiCatalogStaging> children = abiStagingJoinDao.undoMerge(masterRecordId);

        for (AbiCatalogStaging childRecord: children ){
            for (Integer childMmcId : childRecord.mmcProductIdentifiers) {
                if (doesOldMmcProductIdentifierExist(childMmcId)) {
                    for (Integer masterMmcId : masterRecord.mmcProductIdentifiers) {
                        mmcProductIdentifierMapDao.deleteByOldAndNewMmc(childMmcId, masterMmcId);
                    }
                }
            }
        }

        return children;
    }

    public JoinStagingRecordsState getJoinStagingRecordsState(String masterRecordId) {
        return abiStagingJoinDao.getJoinStagingRecordsState(masterRecordId);
    }
}
