package logicole.servers.asset;

import logicole.apis.asset.IAssetScheduleMicroserviceApi;
import logicole.common.datamodels.Note;
import logicole.common.datamodels.asset.businesscontact.BusinessContact;
import logicole.common.datamodels.asset.maintenance.procedure.MaintenanceProcedureRef;
import logicole.common.datamodels.asset.schedule.BusinessContactBulkUpdateWrapper;
import logicole.common.datamodels.asset.schedule.FundingSourceBulkUpdateWrapper;
import logicole.common.datamodels.asset.schedule.QualityBulkUpdateWrapper;
import logicole.common.datamodels.asset.schedule.Review;
import logicole.common.datamodels.asset.schedule.Schedule;
import logicole.common.datamodels.asset.schedule.ScheduleRef;
import logicole.common.datamodels.asset.schedule.ScheduleSummary;
import logicole.common.datamodels.asset.schedule.bulk.BulkResponse;
import logicole.common.datamodels.general.BulkUpdateResult;
import logicole.common.datamodels.general.search.ESearchEngine;
import logicole.common.datamodels.general.search.SearchInput;
import logicole.common.datamodels.general.search.SearchResult;
import logicole.common.datamodels.ref.DataReferenceUpdate;
import logicole.common.servers.servers.Microservice;
import logicole.servers.asset.business.AssetScheduleManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import java.io.IOException;
import java.util.List;

@ApplicationScoped
public class AssetScheduleMicroservice extends Microservice implements IAssetScheduleMicroserviceApi {

    public AssetScheduleMicroservice() {
        super("Asset Schedule");
    }

    @Inject
    private AssetScheduleManager assetScheduleManager;

    @Override
    @PostConstruct
    protected void postConstruct() {
        manager = assetScheduleManager;
    }

    @Override
    public SearchResult<ScheduleSummary> findSchedules(SearchInput searchInput) {
        return assetScheduleManager.findSchedules(searchInput);
    }

    @Override
    public List<Schedule> findBySiteDodaacAndDmlssScheduleSerial(String siteDodaac, Integer dmlssScheduleSerial) {
        return assetScheduleManager.findBySiteDodaacAndDmlssScheduleSerial(siteDodaac, dmlssScheduleSerial);
    }

    @Override
    public ESearchEngine getScheduleSearchEngine() {
        return assetScheduleManager.getScheduleSearchEngine();
    }

    @Override
    public List<Schedule> getSchedulesByAssetId(String assetId) {
        return assetScheduleManager.getSchedulesByAssetId(assetId);
    }

    @Override
    public List<Schedule> getSchedulesByAssetGroupId(String assetGroupId) {
        return assetScheduleManager.getSchedulesByAssetGroupId(assetGroupId);
    }

    @Override
    public List<Schedule> getSchedulesByAssetIds(List<String> assetIds) {
        return assetScheduleManager.getSchedulesByAssetIds(assetIds);
    }

    @Override
    public Schedule findScheduleById(String id) {
        return assetScheduleManager.findScheduleById(id);
    }

    @Override
    public ScheduleRef findScheduleRefById(String id) {
        return assetScheduleManager.findScheduleRefById(id);
    }

    @Override
    public List<Schedule> findSchedulesByIds(List<String> ids) {
        return assetScheduleManager.findSchedulesByIds(ids);
    }

    @Override
    public Schedule saveNewSchedule(Schedule schedule) {
        return assetScheduleManager.saveNewSchedule(schedule);
    }

    @Override
    public List<Schedule> getSchedulesByBusinessContact(BusinessContact businessContact) {
        return assetScheduleManager.getSchedulesByBusinessContact(businessContact);
    }

    @Override
    public Schedule updateScheduleDetail(Schedule s) {
        return assetScheduleManager.updateScheduleDetail(s);
    }

    @Override
    public Schedule updateScheduleAssetRefs(Schedule s) {
        return assetScheduleManager.updateScheduleAssetRefs(s);
    }

    @Override
    public boolean shouldWorkOrdersBeReplaced(Schedule s) {
        return assetScheduleManager.shouldWorkOrdersBeReplaced(s);
    }

    @Override
    public void deleteSchedule(String id) {
        assetScheduleManager.deleteSchedule(id);
    }

    @Override
    public boolean schedulesExistForMaintenanceProcedure(String maintenanceProcedureId) {
        return assetScheduleManager.schedulesExistForMaintenanceProcedure(maintenanceProcedureId);
    }

    @Override
    public Schedule addNote(String id, Note note) {
        return assetScheduleManager.addNote(id, note);
    }

    @Override
    public Schedule saveNote(String id, Note note) {
        return assetScheduleManager.saveNote(id, note);
    }

    @Override
    public Schedule removeNote(String id, Note note) {
        return assetScheduleManager.removeNote(id, note);
    }

    @Override
    public List<String> getScheduleIdsByMaintenanceProcedureId(String maintenanceProcedureId) {
        return assetScheduleManager.getScheduleIdsByMaintenanceProcedureId(maintenanceProcedureId);
    }

    @Override
    public Schedule updateMaintenanceProcedureRef(String scheduleId, MaintenanceProcedureRef newMaintProcRef) {
        return assetScheduleManager.updateMaintenanceProcedureRef(scheduleId, newMaintProcRef);
    }

    @Override
    public List<Schedule> getYearlyAndMonthlySchedulesByAssetAndSkill(String assetId,
                                                                      String skillId,
                                                                      String scheduleIdToExclude) {
        return assetScheduleManager.getYearlyAndMonthlySchedulesByAssetAndSkill(assetId, skillId, scheduleIdToExclude);
    }

    @Override
    public Integer getOpenWorkOrderFutureDaysThresholdConfig() {
        return assetScheduleManager.getOpenWorkOrderFutureDaysThresholdConfig();
    }

    @Override
    public BulkResponse bulkUpdateBusinessContact(BusinessContactBulkUpdateWrapper wrapper) {
        return assetScheduleManager.bulkUpdateBusinessContact(wrapper);
    }

    @Override
    public Integer bulkUpdateQualityAssurance(QualityBulkUpdateWrapper wrapper) {
        return assetScheduleManager.bulkUpdateQualityAssurance(wrapper);
    }

    @Override
    public Integer bulkUpdateQualityControl(QualityBulkUpdateWrapper wrapper) {
        return assetScheduleManager.bulkUpdateQualityControl(wrapper);
    }

    @Override
    public BulkUpdateResult bulkUpdateFundingSource(FundingSourceBulkUpdateWrapper wrapper) {
        return assetScheduleManager.bulkUpdateFundingSource(wrapper);
    }

    @Override
    public BulkUpdateResult bulkDeleteMaterialFundingSource(FundingSourceBulkUpdateWrapper wrapper) {
        return assetScheduleManager.bulkDeleteMaterialFundingSource(wrapper);
    }

    @Override
    public Schedule saveReview(String id, Review review) {
        return assetScheduleManager.saveReview(id, review);
    }

    @Override
    public void processAssetRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        assetScheduleManager.processAssetRefUpdate(dataReferenceUpdate);
    }

    @Override
    public void processFacilityRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        assetScheduleManager.processFacilityRefUpdate(dataReferenceUpdate);
    }

    @Override
    public void processSpaceRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        assetScheduleManager.processSpaceRefUpdate(dataReferenceUpdate);
    }

    @Override
    public void processAssetGroupRefUpdate(DataReferenceUpdate dataReferenceUpdate) throws IOException {
        assetScheduleManager.processAssetGroupRefUpdate(dataReferenceUpdate);
    }

    @Override
    public List<String> findIdsByScheduleIdentifier(String scheduleIdentifier) {
        return assetScheduleManager.findIdsByScheduleIdentifier(scheduleIdentifier);
    }

    @Override
    public long getActiveScheduleCountByAssetId(String assetId) {
        return assetScheduleManager.getActiveScheduleCountByAssetId(assetId);
    }

    @Override
    public int getBulkUpdateRecordLimit() {
        return assetScheduleManager.getBulkUpdateRecordLimit();
    }
}
