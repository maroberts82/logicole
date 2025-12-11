package logicole.apis.abi;

import logicole.common.api.IMicroserviceApi;
import logicole.common.datamodels.abi.staging.ABiManagerBuilder;
import logicole.common.datamodels.abi.staging.AbiCatalogStaging;
import logicole.common.datamodels.abi.staging.MmcProductIdentifierMapRecord;
import logicole.common.datamodels.abi.staging.join.InitiateJoinSettings;
import logicole.common.datamodels.abi.staging.join.JoinRecordCommand;
import logicole.common.datamodels.abi.staging.join.JoinStagingRecordsState;
import logicole.common.datamodels.abi.staging.join.StagingRecordByMmc;
import logicole.common.general.exception.ValidationException;

import javax.ws.rs.*;
import javax.ws.rs.core.MediaType;
import java.util.List;

@Path("/staging/join")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public interface IAbiStagingJoinMicroserviceApi extends IMicroserviceApi {

    @POST
    @Path("/initiateJoinRecordProcess")
    JoinStagingRecordsState initiateJoinRecordProcess(InitiateJoinSettings settings);

    @POST
    @Path("/getMasterRecord")
    AbiCatalogStaging getMasterRecord(JoinRecordCommand joinRecordCommand);

    @POST
    @Path("/processSaveJoinRecordCommand")
    AbiCatalogStaging processSaveJoinRecordCommand(ABiManagerBuilder aBiManagerBuilder) throws ValidationException;

    @POST
    @Path("/doesOldMmcProductIdentifierExist")
    boolean doesOldMmcProductIdentifierExist(Integer childMmcId);

    @POST
    @Path("/insertNewMmcProductList")
    void insertNewMmcProductList(List<MmcProductIdentifierMapRecord> records);

    @POST
    @Path("/saveMasterRecord")
    AbiCatalogStaging saveMasterRecord(ABiManagerBuilder aBiManagerBuilder);

    @POST
    @Path("/setMergedToField")
    Integer setMergedToField(@QueryParam("childId") String childId, @QueryParam("mergedToId") String mergedToId);

    @POST
    @Path("/deleteMergeInitiatedRecord")
    void deleteMergeInitiatedRecord(@QueryParam("masterRecordId") String masterRecordId);

    @GET
    @Path("/getMergePossibilitiesByMmc")
    List<StagingRecordByMmc> getMergePossibilitiesByMmc();

    @GET
    @Path("/getMergedRecordList")
    List<AbiCatalogStaging> getMergedRecordList(@QueryParam("filterData") String filterData);

    @GET
    @Path("/undoMerge")
    List<AbiCatalogStaging> undoMerge(@QueryParam("masterRecordId") String masterRecordId);

    @GET
    @Path("/getJoinStagingRecordsState")
    JoinStagingRecordsState getJoinStagingRecordsState(@QueryParam("masterRecordId") String masterRecordId);
}
