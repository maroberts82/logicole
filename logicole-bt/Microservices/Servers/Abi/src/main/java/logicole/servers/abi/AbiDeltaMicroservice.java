package logicole.servers.abi;

import io.swagger.annotations.ApiOperation;
import logicole.apis.abi.IAbiDeltaMicroserviceApi;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.delta.*;
import logicole.common.general.exception.ObjectNotFoundException;
import logicole.common.servers.servers.Microservice;
import logicole.servers.abi.business.PostProcessManager;
import logicole.servers.abi.business.delta.ABiDeltaManager;
import logicole.servers.abi.business.delta.DeltaRequestQueueManager;

import javax.annotation.PostConstruct;
import javax.enterprise.context.ApplicationScoped;
import javax.inject.Inject;
import javax.ws.rs.QueryParam;
import java.util.List;

@ApplicationScoped
public class AbiDeltaMicroservice extends Microservice implements IAbiDeltaMicroserviceApi {
    @Inject
    private ABiDeltaManager abiDeltaManager;
    @Inject
    DeltaRequestQueueManager deltaRequestQueueManager;
    @Inject
    private PostProcessManager postProcessManager;

    public AbiDeltaMicroservice() {
        super("ABi Delta");
    }

    @PostConstruct
    @Override
    protected void postConstruct(){
        manager = abiDeltaManager;
    }

    @Override
    @ApiOperation(value = "gets the delta record and existing staging record matching it.")
    public DeltaUpdateInformation getDeltaUpdateInformation(@QueryParam("deltaRecordId") String deltaRecordId) {
        return abiDeltaManager.getDeltaUpdateInformation(deltaRecordId);
    }

    @Override
    @ApiOperation(value = "Update ABi Delta Record.")
    public DeltaRecord updateRecord(DeltaRecord updatedRecord) throws ObjectNotFoundException {
        return abiDeltaManager.updateRecord(updatedRecord);
    }

    @Override
    @ApiOperation(value = "inserts a new staging record from the specified delta record.")
    public boolean insertStagingRecord(DeltaRecord deltaRecord) {
        return abiDeltaManager.insertStagingRecord(deltaRecord);
    }

    @Override
    @ApiOperation(value = "updates the staging record from the specified delta record.")
    public boolean updateStagingRecord(@QueryParam("stagingRecordId") String stagingRecordId, DeltaRecord updatedRecord) {
        return abiDeltaManager.updateStagingRecord(stagingRecordId, updatedRecord);
    }

    @Override
    @ApiOperation(value = "deletes the specified delta record.")
    public boolean discardDeltaRecord(@QueryParam("deltaRecordId") String deltaRecordId) {
        return abiDeltaManager.discardDeltaRecord(deltaRecordId);
    }

    @Override
    @ApiOperation(value = "gets the counts of the Delta and Delta Staging records.")
    public DeltaRecordCounts getDeltaRecordCounts() {
        return abiDeltaManager.getDeltaRecordCounts();
    }

    @Override
    @ApiOperation(value = "searches Delta Records with provided filter.")
    public List<DeltaRecord> searchDeltaRecords(
            @QueryParam("filterData") String filterData) {
        return abiDeltaManager.searchDeltaRecords(filterData);
    }

    @Override
    @ApiOperation(value = "gets a list of the current Delta Request Statuses.")
    public List<DeltaRequestStatus> getDeltaRequestStatusList() {
        return deltaRequestQueueManager.getDeltaRequestStatusList();
    }

    @Override
    @ApiOperation(value = "deletes all records for a delta request from the delta request queue.")
    public Integer deleteDeltaRequest(@QueryParam("deltaRequestId") String deltaRequestId) {
        return deltaRequestQueueManager.deleteDeltaRequest(deltaRequestId);
    }

    @Override
    @ApiOperation(value = "deletes delta requests older than the specified number of days")
    public Long deletePriorDeltaRequests(@QueryParam("olderThanDays") Integer olderThanDays) {
        return deltaRequestQueueManager.deletePriorDeltaRequests(olderThanDays);
    }

    @Override
    @ApiOperation(value = "starts process to automatically move delta records to staging collection when possible.")
    public DeltaRequestResponse autoMoveDeltaToStaging() {
        return deltaRequestQueueManager.autoMoveDeltaToStaging();
    }

    @Override
    @ApiOperation(value = "process to move delta records to staging collection when possible.")
    public void processMoveToStagingDeltaRequest(DeltaQueueBuilder deltaQueueBuilder) {
        deltaRequestQueueManager.processMoveToStagingDeltaRequest(deltaQueueBuilder);
    }

    @Override
    @ApiOperation(value = "checks if queued request already exist by the request ID.")
    public boolean queueRecordAlreadyExists(@QueryParam("requestId") String requestId, @QueryParam("deltaRecordId") String deltaRecordId) {
        return deltaRequestQueueManager.queueRecordAlreadyExists(requestId, deltaRecordId);
    }

    @Override
    @ApiOperation(value = "creates a queued request record.")
    public DeltaRequestQueueRecord createQueueRecord(DeltaRequestQueueRecord requestRecord) {
        return deltaRequestQueueManager.createQueueRecord(requestRecord);
    }

    @Override
    @ApiOperation(value = "gets the delta staging record for the given delta record ID.")
    public DeltaStagingRecord getDeltaStagingRecord(@QueryParam("deltaRecordId") String deltaRecordId) {
        return deltaRequestQueueManager.getDeltaStagingRecord(deltaRecordId);
    }

    @Override
    @ApiOperation(value = "gets a count of prior delta requests older than specified days.")
    public Long getPriorDeltaRequestCount(@QueryParam("olderThanDays") Integer olderThanDays) {
        return deltaRequestQueueManager.getPriorDeltaRequestCount(olderThanDays);
    }

    @Override
    public void updateCriticalItemCategoryRefs(CriticalItemCategoryRef ref) {
        abiDeltaManager.updateCriticalItemCategoryRefs(ref);
    }

    @Override
    @ApiOperation(value = "Apply casing rules to given record")
    public DeltaRecord applyFormatting(DeltaRecord updatedRecord) {
        return (DeltaRecord) postProcessManager.applyFormatting(updatedRecord);
    }

}
