package logicole.apis.abi;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.CriticalItemCategoryRef;
import logicole.common.datamodels.abi.delta.*;
import logicole.common.general.exception.ObjectNotFoundException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/delta")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiDeltaMicroserviceApi extends IMicroserviceApi {

    @GET
    @Path("/getDeltaUpdateInformation")
    DeltaUpdateInformation getDeltaUpdateInformation(@QueryParam("deltaRecordId") String deltaRecordId);

    @POST
    @Path("/updateRecord")
    DeltaRecord updateRecord(DeltaRecord updatedRecord) throws ObjectNotFoundException;

    @POST
    @Path("/insertStagingRecord")
    boolean insertStagingRecord(DeltaRecord deltaRecord);

    @POST
    @Path("/updateStagingRecord")
    boolean updateStagingRecord(@QueryParam("stagingRecordId") String stagingRecordId, DeltaRecord updatedRecord);

    @GET
    @Path("/discardDeltaRecord")
    boolean discardDeltaRecord(@QueryParam("deltaRecordId") String deltaRecordId);

    @GET
    @Path("/getDeltaRecordCounts")
    DeltaRecordCounts getDeltaRecordCounts();

    @GET
    @Path("/searchDeltaRecords")
    List<DeltaRecord> searchDeltaRecords(@QueryParam("filterData") String filterData);

    @GET
    @Path("/getDeltaRequestStatusList")
    List<DeltaRequestStatus> getDeltaRequestStatusList();

    @GET
    @Path("/deleteDeltaRequest")
    Integer deleteDeltaRequest(@QueryParam("deltaRequestId") String deltaRequestId);

    @GET
    @Path("/deletePriorDeltaRequests")
    Long deletePriorDeltaRequests(@QueryParam("olderThanDays") Integer olderThanDays);

    @GET
    @Path("/autoMoveDeltaToStaging")
    DeltaRequestResponse autoMoveDeltaToStaging();

    @POST
    @Path("/processMoveToStagingDeltaRequest")
    void processMoveToStagingDeltaRequest(DeltaQueueBuilder deltaQueueBuilder);

    @GET
    @Path("/queueRecordAlreadyExists")
    boolean queueRecordAlreadyExists(@QueryParam("requestId") String requestId, @QueryParam("deltaRecordId") String deltaRecordId);

    @POST
    @Path("/createQueueRecord")
    DeltaRequestQueueRecord createQueueRecord(DeltaRequestQueueRecord requestRecord);

    @POST
    @Path("/getDeltaStagingRecord")
    DeltaStagingRecord getDeltaStagingRecord(@QueryParam("deltaRecordId") String deltaRecordId);

    @GET
    @Path("/getPriorDeltaRequestCount")
    Long getPriorDeltaRequestCount(@QueryParam("olderThanDays") Integer olderThanDays);

    @POST
    @Path("/updateCriticalItemCategoryRefs")
    void updateCriticalItemCategoryRefs(CriticalItemCategoryRef ref);

    @POST
    @Path("/applyFormatting")
    DeltaRecord applyFormatting(DeltaRecord updatedRecord);

}


